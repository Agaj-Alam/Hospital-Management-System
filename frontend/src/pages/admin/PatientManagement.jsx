import { useEffect } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { fetchPatients, togglePatientStatus } from '../../store/slices/patientSlice';
import DataTable from '../../components/DataTable';
import LoadingSpinner from '../../components/LoadingSpinner';
import toast from 'react-hot-toast';

const PatientManagement = () => {
  const dispatch = useDispatch();
  const { list, loading } = useSelector(s => s.patients);
  useEffect(() => { dispatch(fetchPatients()); }, [dispatch]);

  const handleToggle = async (id) => {
    const r = await dispatch(togglePatientStatus(id));
    if (togglePatientStatus.fulfilled.match(r)) toast.success('Status updated');
  };

  const columns = [
    { key: 'name', label: 'Name' },
    { key: 'email', label: 'Email' },
    { key: 'phone', label: 'Phone' },
    { key: 'gender', label: 'Gender' },
    { key: 'bloodGroup', label: 'Blood Group' },
    { key: 'active', label: 'Status', render: (row) => (
      <span className={`px-2 py-0.5 text-xs rounded-full ${row.active ? 'bg-emerald-100 text-emerald-700' : 'bg-red-100 text-red-700'}`}>
        {row.active ? 'Active' : 'Blocked'}
      </span>
    )},
    { key: 'actions', label: 'Actions', render: (row) => (
      <button onClick={() => handleToggle(row.id)}
        className={`text-sm font-medium ${row.active ? 'text-red-500 hover:text-red-700' : 'text-emerald-500 hover:text-emerald-700'}`}>
        {row.active ? 'Block' : 'Unblock'}
      </button>
    )},
  ];

  if (loading) return <LoadingSpinner />;

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold text-gray-800">Patient Management</h1>
      <DataTable columns={columns} data={list} searchable emptyMessage="No patients found" />
    </div>
  );
};

export default PatientManagement;
