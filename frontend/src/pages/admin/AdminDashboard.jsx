import { useEffect, useState } from 'react';
import { adminAPI } from '../../api/endpoints';
import StatsCard from '../../components/StatsCard';
import LoadingSpinner from '../../components/LoadingSpinner';
import { HiUsers, HiUserGroup, HiCalendar, HiCurrencyRupee, HiClock, HiCheckCircle, HiOfficeBuilding, HiChartBar } from 'react-icons/hi';

const AdminDashboard = () => {
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    adminAPI.getDashboard().then(res => { setStats(res.data); setLoading(false); }).catch(() => setLoading(false));
  }, []);

  if (loading) return <LoadingSpinner />;

  const cards = [
    { title: 'Total Doctors', value: stats?.totalDoctors || 0, icon: HiUsers, color: 'primary' },
    { title: 'Total Patients', value: stats?.totalPatients || 0, icon: HiUserGroup, color: 'accent' },
    { title: 'Total Appointments', value: stats?.totalAppointments || 0, icon: HiCalendar, color: 'blue' },
    { title: 'Revenue', value: `₹${stats?.totalRevenue || 0}`, icon: HiCurrencyRupee, color: 'emerald' },
    { title: 'Pending', value: stats?.pendingAppointments || 0, icon: HiClock, color: 'amber' },
    { title: 'Completed', value: stats?.completedAppointments || 0, icon: HiCheckCircle, color: 'emerald' },
    { title: "Today's Appointments", value: stats?.todayAppointments || 0, icon: HiChartBar, color: 'primary' },
    { title: 'Departments', value: stats?.totalDepartments || 0, icon: HiOfficeBuilding, color: 'accent' },
  ];

  return (
    <div className="space-y-6">
      <div className="bg-gradient-to-r from-primary-700 to-accent-600 rounded-2xl p-6 text-white shadow-xl">
        <h1 className="text-2xl font-bold">Admin Dashboard 🏥</h1>
        <p className="text-white/80 mt-1">Complete hospital overview and management</p>
      </div>

      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        {cards.map(c => <StatsCard key={c.title} {...c} />)}
      </div>
    </div>
  );
};

export default AdminDashboard;
