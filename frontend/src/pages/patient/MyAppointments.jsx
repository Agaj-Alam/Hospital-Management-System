import { useEffect, useState } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { fetchPatientAppointments, cancelAppointment } from '../../store/slices/appointmentSlice';
import StatusBadge from '../../components/StatusBadge';
import LoadingSpinner from '../../components/LoadingSpinner';
import toast from 'react-hot-toast';

const MyAppointments = () => {
  const dispatch = useDispatch();
  const { list, loading } = useSelector(s => s.appointments);
  const [activeTab, setActiveTab] = useState('upcoming');

  useEffect(() => { dispatch(fetchPatientAppointments()); }, [dispatch]);

  const handleCancel = async (id) => {
    if (!confirm('Cancel this appointment?')) return;
    const r = await dispatch(cancelAppointment(id));
    if (cancelAppointment.fulfilled.match(r)) toast.success('Appointment cancelled');
    else toast.error('Failed to cancel');
  };

  if (loading) return <LoadingSpinner />;

  const today = new Date().toISOString().split('T')[0];
  const upcoming = list.filter(a => a.appointmentDate >= today && a.status !== 'CANCELLED' && a.status !== 'COMPLETED');
  const past = list.filter(a => a.appointmentDate < today || a.status === 'CANCELLED' || a.status === 'COMPLETED');
  
  const displayList = activeTab === 'upcoming' ? upcoming : past;

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <h1 className="text-2xl font-bold text-gray-800">My Appointments</h1>
        <div className="flex bg-gray-100 p-1 rounded-lg self-start">
          <button onClick={() => setActiveTab('upcoming')} className={`px-4 py-2 text-sm font-medium rounded-md transition-all ${activeTab === 'upcoming' ? 'bg-white text-primary-600 shadow-sm' : 'text-gray-500 hover:text-gray-700'}`}>Upcoming</button>
          <button onClick={() => setActiveTab('past')} className={`px-4 py-2 text-sm font-medium rounded-md transition-all ${activeTab === 'past' ? 'bg-white text-primary-600 shadow-sm' : 'text-gray-500 hover:text-gray-700'}`}>History</button>
        </div>
      </div>
      
      {displayList.length === 0 ? (
        <div className="card text-center py-12 text-gray-400">No {activeTab} appointments found</div>
      ) : (
        <div className="space-y-3">
          {displayList.map(apt => (
            <div key={apt.id} className={`card flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4 ${apt.status === 'CANCELLED' ? 'opacity-75' : ''}`}>
              <div className="flex-1">
                <div className="flex items-center gap-2 mb-1">
                  <h3 className="font-semibold text-gray-800">Dr. {apt.doctorName}</h3>
                  <StatusBadge status={apt.status} />
                </div>
                <p className="text-sm text-gray-500">{apt.doctorSpecialization}</p>
                <p className="text-sm text-gray-600 mt-1">📅 {apt.appointmentDate} at {apt.appointmentTime}</p>
                {apt.reason && <p className="text-sm text-gray-500 mt-1">Reason: {apt.reason}</p>}
                {apt.notes && <p className="text-sm text-primary-600 mt-1 bg-primary-50 p-2 rounded inline-block">Doctor's Note: {apt.notes}</p>}
              </div>
              <div className="text-right flex flex-col items-end gap-2">
                <p className="text-sm font-semibold text-gray-700">₹{apt.consultationFee}</p>
                <StatusBadge status={apt.paymentStatus} />
                {apt.status === 'PENDING' && apt.appointmentDate >= today && (
                  <button onClick={() => handleCancel(apt.id)} className="text-sm text-red-500 hover:text-red-700 font-medium">Cancel Appointment</button>
                )}
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default MyAppointments;
