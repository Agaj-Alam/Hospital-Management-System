import { useEffect, useState } from 'react';
import { adminAPI } from '../../api/endpoints';
import StatsCard from '../../components/StatsCard';
import LoadingSpinner from '../../components/LoadingSpinner';
import { HiCurrencyRupee, HiCalendar, HiCheckCircle, HiXCircle } from 'react-icons/hi';

const Reports = () => {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    adminAPI.getReports().then(res => { setData(res.data); setLoading(false); }).catch(() => setLoading(false));
  }, []);

  if (loading) return <LoadingSpinner />;

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold text-gray-800">Reports & Analytics</h1>
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <StatsCard title="Total Revenue" value={`₹${data?.totalRevenue || 0}`} icon={HiCurrencyRupee} color="emerald" />
        <StatsCard title="Total Appointments" value={data?.totalAppointments || 0} icon={HiCalendar} color="primary" />
        <StatsCard title="Completed" value={data?.completedAppointments || 0} icon={HiCheckCircle} color="accent" />
        <StatsCard title="Cancelled" value={data?.cancelledAppointments || 0} icon={HiXCircle} color="red" />
      </div>

      <div className="card">
        <h2 className="text-lg font-bold text-gray-800 mb-4">Monthly Summary</h2>
        <p className="text-gray-500">Revenue and appointment analytics are displayed above. For detailed CSV export, connect a reporting library.</p>
      </div>
    </div>
  );
};

export default Reports;
