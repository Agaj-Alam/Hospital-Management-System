import { useEffect, useState } from 'react';
import { useSelector } from 'react-redux';
import { doctorAPI } from '../../api/endpoints';
import StatsCard from '../../components/StatsCard';
import StatusBadge from '../../components/StatusBadge';
import LoadingSpinner from '../../components/LoadingSpinner';
import { HiCalendar, HiUsers, HiCurrencyRupee } from 'react-icons/hi';

const DoctorDashboard = () => {
  const { user } = useSelector(s => s.auth);
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    doctorAPI.getDashboard().then(res => { setData(res.data); setLoading(false); }).catch(() => setLoading(false));
  }, []);

  if (loading) return <LoadingSpinner />;
  const today = data?.todayAppointments || [];

  return (
    <div className="space-y-6">
      <div className="bg-gradient-to-r from-accent-600 to-accent-800 rounded-2xl p-6 text-white shadow-xl">
        <h1 className="text-2xl font-bold">Welcome, {user?.name}! 🩺</h1>
        <p className="text-accent-100 mt-1">Your clinic dashboard for today</p>
      </div>

      <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
        <StatsCard title="Today's Appointments" value={today.length} icon={HiCalendar} color="primary" />
        <StatsCard title="Total Patients" value={data?.totalPatients || 0} icon={HiUsers} color="accent" />
        <StatsCard title="Fee" value={`₹${data?.profile?.consultationFee || 0}`} icon={HiCurrencyRupee} color="emerald" />
      </div>

      <div className="card">
        <h2 className="text-lg font-bold text-gray-800 mb-4">Today's Schedule</h2>
        {today.length === 0 ? (
          <p className="text-gray-400 text-center py-8">No appointments today</p>
        ) : (
          <div className="space-y-3">
            {today.map(apt => (
              <div key={apt.id} className="flex items-center justify-between p-4 bg-gray-50 rounded-xl">
                <div>
                  <p className="font-semibold text-gray-800">{apt.patientName}</p>
                  <p className="text-sm text-gray-500">{apt.reason || 'No reason specified'}</p>
                </div>
                <div className="flex items-center gap-3">
                  <span className="bg-primary-100 text-primary-800 text-xs font-bold px-2 py-1 rounded-full">Queue: #{apt.queueNumber}</span>
                  <StatusBadge status={apt.status} />
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
};

export default DoctorDashboard;
