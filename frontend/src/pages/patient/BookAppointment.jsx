import { useEffect, useState } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { fetchDoctors } from '../../store/slices/doctorSlice';
import { fetchDepartments } from '../../store/slices/departmentSlice';
import { bookAppointment } from '../../store/slices/appointmentSlice';
import { publicAPI, patientAPI } from '../../api/endpoints';
import LoadingSpinner from '../../components/LoadingSpinner';
import toast from 'react-hot-toast';

const BookAppointment = () => {
  const dispatch = useDispatch();
  const { list: doctors, loading: docLoading } = useSelector(s => s.doctors);
  const { list: departments } = useSelector(s => s.departments);
  const [selectedDept, setSelectedDept] = useState('');
  const [selectedDoc, setSelectedDoc] = useState(null);
  const [form, setForm] = useState({ doctorId: '', appointmentDate: '', reason: '', paymentMethod: 'CASH' });
  const [queueStatus, setQueueStatus] = useState(null);
  const [loadingQueue, setLoadingQueue] = useState(false);

  useEffect(() => { dispatch(fetchDoctors()); dispatch(fetchDepartments()); }, [dispatch]);

  const filteredDocs = selectedDept ? doctors.filter(d => d.departmentId === Number(selectedDept)) : doctors;

  const handleDoctorSelect = (doc) => {
    setSelectedDoc(doc);
    setForm({ ...form, doctorId: doc.id });
    if (form.appointmentDate) fetchQueueStatus(doc.id, form.appointmentDate);
  };

  const handleDateChange = (e) => {
    const date = e.target.value;
    setForm({ ...form, appointmentDate: date });
    if (selectedDoc) fetchQueueStatus(selectedDoc.id, date);
  };

  const fetchQueueStatus = async (docId, date) => {
    setLoadingQueue(true);
    try {
      const res = await publicAPI.getQueueStatus(docId, date);
      setQueueStatus(res.data);
    } catch {
      toast.error('Failed to load availability for this date');
    } finally {
      setLoadingQueue(false);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    await executeBooking();
  };

  const executeBooking = async () => {
    const result = await dispatch(bookAppointment(form));
    if (bookAppointment.fulfilled.match(result)) {
      const appointmentId = result.payload.id;
      
      if (form.paymentMethod !== 'CASH' && form.paymentMethod !== 'INSURANCE') {
        initiateRazorpayPayment(appointmentId);
      } else {
        toast.success(`Appointment booked! Your queue number is ${result.payload.queueNumber}`);
        setForm({ doctorId: '', appointmentDate: '', reason: '', paymentMethod: 'CASH' });
        setSelectedDoc(null);
      }
    } else {
      toast.error(result.payload || 'Booking failed');
    }
  };

  const initiateRazorpayPayment = async (appointmentId) => {
    try {
      const orderRes = await patientAPI.createRazorpayOrder(appointmentId);
      const orderData = JSON.parse(orderRes.data);

      const options = {
        key: 'rzp_test_Smvkb823xB1Csc', // Using the provided Razorpay Key ID
        amount: orderData.amount,
        currency: orderData.currency,
        name: 'MedCare HMS',
        description: 'Consultation Fee',
        order_id: orderData.id,
        handler: async function (response) {
          try {
            const verifyRes = await patientAPI.verifyRazorpayPayment(response);
            if (verifyRes.data.success) {
              toast.success('Payment successful and appointment confirmed! Check your appointments for queue number.');
              setForm({ doctorId: '', appointmentDate: '', reason: '', paymentMethod: 'CASH' });
              setSelectedDoc(null);
            } else {
              toast.error('Payment verification failed');
            }
          } catch (err) {
            toast.error('Payment verification error');
          }
        },
        prefill: {
          name: '',
          email: '',
          contact: ''
        },
        theme: {
          color: '#0284c7'
        }
      };

      const rzp = new window.Razorpay(options);
      rzp.on('payment.failed', function (response) {
        toast.error('Payment failed: ' + response.error.description);
      });
      rzp.open();
    } catch (error) {
      toast.error('Failed to initiate payment gateway');
    }
  };

  if (docLoading) return <LoadingSpinner />;

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold text-gray-800">Book Appointment</h1>

      {/* Department Filter */}
      <div className="card">
        <h2 className="font-semibold text-gray-700 mb-3">Filter by Department</h2>
        <select value={selectedDept} onChange={e => setSelectedDept(e.target.value)} className="input-field">
          <option value="">All Departments</option>
          {departments.map(d => <option key={d.id} value={d.id}>{d.name}</option>)}
        </select>
      </div>

      {/* Doctor Selection */}
      <div className="card">
        <h2 className="font-semibold text-gray-700 mb-3">Select Doctor</h2>
        <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
          {filteredDocs.map(doc => (
            <div key={doc.id} onClick={() => handleDoctorSelect(doc)}
              className={`p-4 rounded-xl border-2 cursor-pointer transition-all ${selectedDoc?.id === doc.id ? 'border-primary-500 bg-primary-50' : 'border-gray-200 hover:border-primary-300'}`}>
              <p className="font-semibold text-gray-800">{doc.name}</p>
              <p className="text-sm text-gray-500">{doc.specialization} • {doc.departmentName}</p>
              <p className="text-sm text-gray-500 mt-1">Hours: {doc.openingTime || '09:00'} - {doc.closingTime || '17:00'}</p>
              <p className="text-sm text-primary-600 font-medium mt-1">₹{doc.consultationFee} • Max {doc.maxBookingsPerDay || 50} bookings/day</p>
            </div>
          ))}
        </div>
      </div>

      {/* Booking Form */}
      {selectedDoc && (
        <form onSubmit={handleSubmit} className="card space-y-4">
          <h2 className="font-semibold text-gray-700">Appointment Details</h2>
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <label className="block text-sm font-medium text-gray-600 mb-1">Date</label>
              <input type="date" required value={form.appointmentDate}
                min={new Date().toISOString().split('T')[0]}
                onChange={handleDateChange} className="input-field" />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-600 mb-1">Queue Info</label>
              <div className={`input-field flex items-center h-full pt-2 ${queueStatus && queueStatus.currentBookings >= queueStatus.maxBookings ? 'bg-red-50 text-red-600' : 'bg-gray-50 text-gray-600'}`}>
                {loadingQueue ? 'Loading...' : 
                 queueStatus ? (
                   queueStatus.currentBookings >= queueStatus.maxBookings ? 
                   'Doctor is fully booked for this date.' : 
                   `${queueStatus.currentBookings} bookings done, ${queueStatus.maxBookings - queueStatus.currentBookings} left today.`
                 ) : 'Select a date to check availability.'}
              </div>
            </div>
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-600 mb-1">Reason for Visit</label>
            <textarea value={form.reason} onChange={e => setForm({ ...form, reason: e.target.value })}
              className="input-field" rows="3" placeholder="Describe your symptoms..." />
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-600 mb-1">Payment Method</label>
            <select value={form.paymentMethod} onChange={e => setForm({ ...form, paymentMethod: e.target.value })} className="input-field">
              {['CASH', 'CREDIT_CARD', 'DEBIT_CARD', 'UPI', 'INSURANCE'].map(m => <option key={m} value={m}>{m.replace('_', ' ')}</option>)}
            </select>
          </div>
          <button type="submit" disabled={queueStatus && queueStatus.currentBookings >= queueStatus.maxBookings} className="btn-primary">
            {form.paymentMethod !== 'CASH' && form.paymentMethod !== 'INSURANCE' ? 'Proceed to Payment' : 'Book Appointment'} — ₹{selectedDoc.consultationFee}
          </button>
        </form>
      )}
    </div>
  );
};

export default BookAppointment;
