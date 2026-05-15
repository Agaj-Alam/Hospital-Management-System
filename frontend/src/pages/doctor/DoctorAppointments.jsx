import { useEffect, useState } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { fetchDoctorAppointments, updateAppointmentStatus } from '../../store/slices/appointmentSlice';
import StatusBadge from '../../components/StatusBadge';
import Modal from '../../components/Modal';
import LoadingSpinner from '../../components/LoadingSpinner';
import toast from 'react-hot-toast';

const DoctorAppointments = () => {
  const dispatch = useDispatch();
  const { list, loading } = useSelector(s => s.appointments);
  const [selectedApt, setSelectedApt] = useState(null);
  const [notes, setNotes] = useState('');
  const [filter, setFilter] = useState('ALL');

  useEffect(() => { dispatch(fetchDoctorAppointments()); }, [dispatch]);

  const handleStatus = async (id, status) => {
    const r = await dispatch(updateAppointmentStatus({ id, data: { status, notes } }));
    if (updateAppointmentStatus.fulfilled.match(r)) {
      toast.success(`Appointment ${status.toLowerCase()}`);
      setSelectedApt(null); setNotes('');
    } else toast.error('Failed to update');
  };

  const filtered = filter === 'ALL' ? list : list.filter(a => a.status === filter);
  if (loading) return <LoadingSpinner />;

  return (
    <div className="space-y-6">
      <div className="flex justify-between items-center">
        <h1 className="text-2xl font-bold text-gray-800">Appointments</h1>
        <select value={filter} onChange={e => setFilter(e.target.value)} className="input-field w-auto">
          {['ALL', 'PENDING', 'CONFIRMED', 'COMPLETED', 'CANCELLED', 'REJECTED'].map(s => <option key={s} value={s}>{s}</option>)}
        </select>
      </div>

      <div className="space-y-3">
        {filtered.map(apt => (
          <div key={apt.id} className="card flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4">
            <div className="flex-1">
              <div className="flex items-center gap-2 mb-1">
                <span className="bg-primary-100 text-primary-800 text-xs font-bold px-2 py-1 rounded-full">Queue: #{apt.queueNumber}</span>
                <h3 className="font-semibold text-gray-800">{apt.patientName}</h3>
                <StatusBadge status={apt.status} />
              </div>
              <p className="text-sm text-gray-600">📅 {apt.appointmentDate}</p>
              {apt.reason && <p className="text-sm text-gray-500 mt-1">{apt.reason}</p>}
            </div>
            {apt.status === 'PENDING' && (
              <div className="flex gap-2">
                <button onClick={() => handleStatus(apt.id, 'CONFIRMED')} className="btn-success text-sm px-4 py-2">Accept</button>
                <button onClick={() => handleStatus(apt.id, 'REJECTED')} className="btn-danger text-sm px-4 py-2">Reject</button>
              </div>
            )}
            {apt.status === 'CONFIRMED' && (
              <button onClick={() => setSelectedApt(apt)} className="btn-primary text-sm px-4 py-2 whitespace-nowrap">Next Patient & Complete</button>
            )}
          </div>
        ))}
      </div>

      <Modal isOpen={!!selectedApt} onClose={() => setSelectedApt(null)} title="Complete Appointment">
        <div className="space-y-4">
          <p className="text-sm text-gray-600">Patient: <strong>{selectedApt?.patientName}</strong></p>
          <textarea value={notes} onChange={e => setNotes(e.target.value)}
            className="input-field" rows="4" placeholder="Add notes about the visit..." />
          <button onClick={() => handleStatus(selectedApt.id, 'COMPLETED')} className="btn-primary w-full">Mark as Completed</button>
        </div>
      </Modal>
    </div>
  );
};

export default DoctorAppointments;
