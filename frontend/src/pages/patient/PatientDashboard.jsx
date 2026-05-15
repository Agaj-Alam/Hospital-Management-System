import { useEffect, useState } from 'react';
import { useSelector } from 'react-redux';
import { patientAPI } from '../../api/endpoints';
import StatsCard from '../../components/StatsCard';
import StatusBadge from '../../components/StatusBadge';
import LoadingSpinner from '../../components/LoadingSpinner';
import { HiCalendar, HiClock, HiUser } from 'react-icons/hi';

const PatientDashboard = () => {
  const { user } = useSelector(state => state.auth);
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    patientAPI.getDashboard().then(res => { setData(res.data); setLoading(false); }).catch(() => setLoading(false));
  }, []);

  if (loading) return <LoadingSpinner />;

  const upcoming = data?.upcomingAppointments || [];

  return (
    <div className="space-y-6">
      {/* Welcome */}
      <div className="bg-gradient-to-r from-primary-600 to-primary-800 rounded-2xl p-6 text-white shadow-xl">
        <h1 className="text-2xl font-bold">Welcome back, {user?.name}! 👋</h1>
        <p className="text-primary-200 mt-1">Here's your health dashboard overview</p>
      </div>

      {/* Stats */}
      <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
        <StatsCard title="Upcoming" value={upcoming.length} icon={HiCalendar} color="primary" />
        <StatsCard title="Next Appointment" value={upcoming[0]?.appointmentDate || 'None'} icon={HiClock} color="accent" />
        <StatsCard title="Profile Status" value="Active" icon={HiUser} color="emerald" />
      </div>

      {/* Upcoming Appointments */}
      <div className="card">
        <h2 className="text-lg font-bold text-gray-800 mb-4">Upcoming Appointments</h2>
        {upcoming.length === 0 ? (
          <p className="text-gray-400 text-center py-8">No upcoming appointments</p>
        ) : (
          <div className="space-y-3">
            {upcoming.slice(0, 5).map(apt => (
              <div key={apt.id} className="flex items-center justify-between p-4 bg-gray-50 rounded-xl">
                <div>
                  <p className="font-semibold text-gray-800">{apt.doctorName}</p>
                  <p className="text-sm text-gray-500">{apt.doctorSpecialization}</p>
                </div>
                <div className="text-right">
                  <p className="text-sm font-medium text-gray-700">{apt.appointmentDate}</p>
                  <p className="text-xs text-gray-500">{apt.appointmentTime}</p>
                </div>
                <StatusBadge status={apt.status} />
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
};

export default PatientDashboard;
