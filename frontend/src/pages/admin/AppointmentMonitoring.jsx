import { useEffect } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { fetchAllAppointments } from '../../store/slices/appointmentSlice';
import DataTable from '../../components/DataTable';
import StatusBadge from '../../components/StatusBadge';
import LoadingSpinner from '../../components/LoadingSpinner';

const AppointmentMonitoring = () => {
  const dispatch = useDispatch();
  const { list, loading } = useSelector(s => s.appointments);
  useEffect(() => { dispatch(fetchAllAppointments()); }, [dispatch]);

  const columns = [
    { key: 'id', label: 'ID' },
    { key: 'patientName', label: 'Patient' },
    { key: 'doctorName', label: 'Doctor' },
    { key: 'doctorSpecialization', label: 'Specialization' },
    { key: 'appointmentDate', label: 'Date' },
    { key: 'appointmentTime', label: 'Time' },
    { key: 'status', label: 'Status', render: (row) => <StatusBadge status={row.status} /> },
    { key: 'paymentStatus', label: 'Payment', render: (row) => <StatusBadge status={row.paymentStatus} /> },
  ];

  if (loading) return <LoadingSpinner />;

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold text-gray-800">Appointment Monitoring</h1>
      <DataTable columns={columns} data={list} searchable />
    </div>
  );
};

export default AppointmentMonitoring;
