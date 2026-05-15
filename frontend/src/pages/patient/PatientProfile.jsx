import { useEffect, useState } from 'react';
import { patientAPI } from '../../api/endpoints';
import { authAPI } from '../../api/endpoints';
import LoadingSpinner from '../../components/LoadingSpinner';
import toast from 'react-hot-toast';

const PatientProfile = () => {
  const [profile, setProfile] = useState(null);
  const [loading, setLoading] = useState(true);
  const [passwords, setPasswords] = useState({ currentPassword: '', newPassword: '' });

  useEffect(() => {
    patientAPI.getProfile().then(res => { setProfile(res.data); setLoading(false); }).catch(() => setLoading(false));
  }, []);

  const handleUpdate = async (e) => {
    e.preventDefault();
    try {
      const res = await patientAPI.updateProfile(profile);
      setProfile(res.data);
      toast.success('Profile updated!');
    } catch { toast.error('Update failed'); }
  };

  const handleImageUpload = async (e) => {
    const file = e.target.files[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onloadend = async () => {
      try {
        await patientAPI.uploadProfileImage({ image: reader.result });
        setProfile({ ...profile, profileImage: reader.result });
        toast.success('Profile picture updated!');
      } catch {
        toast.error('Failed to update picture');
      }
    };
    reader.readAsDataURL(file);
  };

  const handlePasswordChange = async (e) => {
    e.preventDefault();
    try {
      await authAPI.changePassword(passwords);
      toast.success('Password changed!');
      setPasswords({ currentPassword: '', newPassword: '' });
    } catch { toast.error('Password change failed'); }
  };

  if (loading) return <LoadingSpinner />;

  const fields = [
    { key: 'name', label: 'Full Name', type: 'text' },
    { key: 'phone', label: 'Phone', type: 'tel' },
    { key: 'dateOfBirth', label: 'Date of Birth', type: 'date' },
    { key: 'gender', label: 'Gender', type: 'select', options: ['Male', 'Female', 'Other'] },
    { key: 'bloodGroup', label: 'Blood Group', type: 'select', options: ['A+', 'A-', 'B+', 'B-', 'O+', 'O-', 'AB+', 'AB-'] },
    { key: 'address', label: 'Address', type: 'text' },
  ];

  return (
    <div className="space-y-6 max-w-2xl">
      <h1 className="text-2xl font-bold text-gray-800">My Profile</h1>

      <div className="card flex items-center gap-6">
        <div className="w-24 h-24 rounded-full bg-gray-200 overflow-hidden flex items-center justify-center border-4 border-white shadow-sm">
          {profile?.profileImage ? (
            <img src={profile.profileImage} alt="Profile" className="w-full h-full object-cover" />
          ) : (
            <span className="text-3xl text-gray-400">{profile?.name?.charAt(0) || '👤'}</span>
          )}
        </div>
        <div>
          <h2 className="text-xl font-bold text-gray-800 mb-1">{profile?.name}</h2>
          <label className="text-sm text-primary-600 hover:text-primary-800 font-medium cursor-pointer">
            Upload New Picture
            <input type="file" accept="image/*" className="hidden" onChange={handleImageUpload} />
          </label>
        </div>
      </div>

      <form onSubmit={handleUpdate} className="card space-y-4">
        <h2 className="font-semibold text-gray-700">Personal Information</h2>
        {fields.map(f => (
          <div key={f.key}>
            <label className="block text-sm font-medium text-gray-600 mb-1">{f.label}</label>
            {f.type === 'select' ? (
              <select value={profile?.[f.key] || ''} onChange={e => setProfile({ ...profile, [f.key]: e.target.value })} className="input-field">
                <option value="">Select</option>
                {f.options.map(o => <option key={o} value={o}>{o}</option>)}
              </select>
            ) : (
              <input type={f.type} value={profile?.[f.key] || ''} onChange={e => setProfile({ ...profile, [f.key]: e.target.value })} className="input-field" />
            )}
          </div>
        ))}
        <button type="submit" className="btn-primary">Save Changes</button>
      </form>

      <form onSubmit={handlePasswordChange} className="card space-y-4">
        <h2 className="font-semibold text-gray-700">Change Password</h2>
        <input type="password" placeholder="Current Password" required value={passwords.currentPassword}
          onChange={e => setPasswords({ ...passwords, currentPassword: e.target.value })} className="input-field" />
        <input type="password" placeholder="New Password" required minLength={6} value={passwords.newPassword}
          onChange={e => setPasswords({ ...passwords, newPassword: e.target.value })} className="input-field" />
        <button type="submit" className="btn-secondary">Change Password</button>
      </form>
    </div>
  );
};

export default PatientProfile;
