import { useEffect } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { fetchAllPayments } from '../../store/slices/paymentSlice';
import DataTable from '../../components/DataTable';
import StatusBadge from '../../components/StatusBadge';
import LoadingSpinner from '../../components/LoadingSpinner';

const PaymentManagement = () => {
  const dispatch = useDispatch();
  const { list, loading } = useSelector(s => s.payments);
  useEffect(() => { dispatch(fetchAllPayments()); }, [dispatch]);

  const columns = [
    { key: 'id', label: 'ID' },
    { key: 'patientName', label: 'Patient' },
    { key: 'doctorName', label: 'Doctor' },
    { key: 'amount', label: 'Amount', render: (r) => `₹${r.amount}` },
    { key: 'paymentMethod', label: 'Method', render: (r) => r.paymentMethod.replace('_', ' ') },
    { key: 'status', label: 'Status', render: (r) => <StatusBadge status={r.status} /> },
    { key: 'transactionDate', label: 'Date' },
  ];

  if (loading) return <LoadingSpinner />;

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold text-gray-800">Payment Management</h1>
      <DataTable columns={columns} data={list} searchable />
    </div>
  );
};

export default PaymentManagement;
