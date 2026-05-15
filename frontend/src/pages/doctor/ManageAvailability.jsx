import { useEffect, useState } from 'react';
import { doctorAPI } from '../../api/endpoints';
import LoadingSpinner from '../../components/LoadingSpinner';
import toast from 'react-hot-toast';
import { useSelector } from 'react-redux';

const ManageAvailability = () => {
  const { user } = useSelector(s => s.auth);
  const [loading, setLoading] = useState(true);
  const [profileLoading, setProfileLoading] = useState(false);
  const [form, setForm] = useState({ 
    name: '', email: '', specialization: '', consultationFee: 0, departmentId: 1, 
    openingTime: '09:00', closingTime: '17:00', maxBookingsPerDay: 50 
  });

  useEffect(() => {
    doctorAPI.getDashboard().then(res => {
      const profile = res.data.profile;
      if (profile) {
        setForm({
          name: profile.name || '',
          email: profile.email || '',
          password: 'dummy_password', // won't be updated if not changed in backend or we just pass a placeholder
          specialization: profile.specialization || '',
          consultationFee: profile.consultationFee || 0,
          departmentId: profile.departmentId || 1,
          openingTime: profile.openingTime ? profile.openingTime.slice(0,5) : '09:00',
          closingTime: profile.closingTime ? profile.closingTime.slice(0,5) : '17:00',
          maxBookingsPerDay: profile.maxBookingsPerDay || 50
        });
      }
      setLoading(false);
    }).catch(() => setLoading(false));
  }, []);

  const handleUpdate = async (e) => {
    e.preventDefault();
    setProfileLoading(true);
    try {
      await doctorAPI.updateProfile(form);
      toast.success('Queue Configuration Updated Successfully!');
    } catch {
      toast.error('Failed to update configuration');
    } finally {
      setProfileLoading(false);
    }
  };

  if (loading) return <LoadingSpinner />;

  return (
    <div className="space-y-6 max-w-2xl mx-auto">
      <div className="flex justify-between items-center">
        <h1 className="text-2xl font-bold text-gray-800">Queue Configuration</h1>
      </div>

      <div className="card">
        <p className="text-gray-600 mb-6">Set your daily opening and closing hours, and limit the maximum number of patient bookings per day. Patients will automatically be assigned a queue number.</p>
        
        <form onSubmit={handleUpdate} className="space-y-4">
          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Opening Time</label>
              <input type="time" required value={form.openingTime} onChange={e => setForm({ ...form, openingTime: e.target.value })} className="input-field" />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Closing Time</label>
              <input type="time" required value={form.closingTime} onChange={e => setForm({ ...form, closingTime: e.target.value })} className="input-field" />
            </div>
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Maximum Bookings Per Day</label>
            <input type="number" min="1" max="200" required value={form.maxBookingsPerDay} onChange={e => setForm({ ...form, maxBookingsPerDay: parseInt(e.target.value) })} className="input-field" />
          </div>
          <button type="submit" disabled={profileLoading} className="btn-primary w-full mt-4">
            {profileLoading ? 'Updating...' : 'Save Configuration'}
          </button>
        </form>
      </div>
    </div>
  );
};

export default ManageAvailability;
