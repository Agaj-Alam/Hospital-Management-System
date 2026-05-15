import { useEffect } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { fetchPatientPayments } from '../../store/slices/paymentSlice';
import StatusBadge from '../../components/StatusBadge';
import LoadingSpinner from '../../components/LoadingSpinner';

const PaymentHistory = () => {
  const dispatch = useDispatch();
  const { list, loading } = useSelector(s => s.payments);
  useEffect(() => { dispatch(fetchPatientPayments()); }, [dispatch]);

  if (loading) return <LoadingSpinner />;

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold text-gray-800">Payment History</h1>
      {list.length === 0 ? (
        <div className="card text-center py-12 text-gray-400">No payments yet</div>
      ) : (
        <div className="space-y-3">
          {list.map(p => (
            <div key={p.id} className="card flex items-center justify-between">
              <div>
                <p className="font-semibold text-gray-800">Dr. {p.doctorName}</p>
                <p className="text-sm text-gray-500">{p.transactionDate}</p>
                <p className="text-xs text-gray-400">{p.paymentMethod.replace('_', ' ')}</p>
              </div>
              <div className="text-right">
                <p className="text-lg font-bold text-gray-800">₹{p.amount}</p>
                <StatusBadge status={p.status} />
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default PaymentHistory;
