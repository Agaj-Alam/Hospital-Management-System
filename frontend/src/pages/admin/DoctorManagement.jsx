import { useEffect, useState } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { fetchDoctors, addDoctor, deleteDoctor, removeDoctor } from '../../store/slices/doctorSlice';
import { adminAPI } from '../../api/endpoints';
import { fetchDepartments } from '../../store/slices/departmentSlice';
import Modal from '../../components/Modal';
import LoadingSpinner from '../../components/LoadingSpinner';
import toast from 'react-hot-toast';

const DoctorManagement = () => {
  const dispatch = useDispatch();
  const { list: doctors, loading } = useSelector(s => s.doctors);
  const { list: departments } = useSelector(s => s.departments);
  const [showModal, setShowModal] = useState(false);
  const [search, setSearch] = useState('');
  const [form, setForm] = useState({
    name: '', email: '', password: '', phone: '', specialization: '',
    qualification: '', experienceYears: '', consultationFee: '', bio: '', departmentId: ''
  });

  useEffect(() => { dispatch(fetchDoctors()); dispatch(fetchDepartments()); }, [dispatch]);

  const handleAdd = async (e) => {
    e.preventDefault();
    const r = await dispatch(addDoctor({ ...form, experienceYears: Number(form.experienceYears), consultationFee: Number(form.consultationFee), departmentId: Number(form.departmentId) }));
    if (addDoctor.fulfilled.match(r)) { toast.success('Doctor added!'); setShowModal(false); }
    else toast.error(r.payload || 'Failed');
  };

  const handleDelete = async (id) => {
    if (!confirm('Deactivate this doctor?')) return;
    const r = await dispatch(deleteDoctor(id));
    if (deleteDoctor.fulfilled.match(r)) toast.success('Doctor deactivated');
  };

  const handleRemove = async (id) => {
    if (!confirm('WARNING: Completely remove this doctor? This action cannot be undone and will delete all their appointments.')) return;
    const r = await dispatch(removeDoctor(id));
    if (removeDoctor.fulfilled.match(r)) toast.success('Doctor removed completely');
    else toast.error('Failed to remove doctor');
  };

  const handleImageUpload = async (id, e) => {
    const file = e.target.files[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onloadend = async () => {
      try {
        await adminAPI.uploadDoctorImage(id, { image: reader.result });
        toast.success('Image uploaded successfully');
        dispatch(fetchDoctors());
      } catch {
        toast.error('Failed to upload image');
      }
    };
    reader.readAsDataURL(file);
  };

  const filtered = doctors.filter(d => d.name.toLowerCase().includes(search.toLowerCase()) || d.specialization.toLowerCase().includes(search.toLowerCase()));
  if (loading) return <LoadingSpinner />;

  return (
    <div className="space-y-6">
      <div className="flex justify-between items-center">
        <h1 className="text-2xl font-bold text-gray-800">Doctor Management</h1>
        <button onClick={() => setShowModal(true)} className="btn-primary">+ Add Doctor</button>
      </div>

      <input type="text" value={search} onChange={e => setSearch(e.target.value)} className="input-field" placeholder="Search doctors..." />

      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
        {filtered.map(doc => (
          <div key={doc.id} className="card">
            <div className="flex items-start justify-between">
              <div>
                <h3 className="font-bold text-gray-800">{doc.name}</h3>
                <p className="text-sm text-primary-600">{doc.specialization}</p>
                <p className="text-xs text-gray-500">{doc.departmentName}</p>
              </div>
              <span className={`px-2 py-0.5 text-xs rounded-full ${doc.active ? 'bg-emerald-100 text-emerald-700' : 'bg-red-100 text-red-700'}`}>
                {doc.active ? 'Active' : 'Inactive'}
              </span>
            </div>
            <div className="mt-3 text-sm text-gray-600 space-y-1">
              <p>📧 {doc.email}</p>
              <p>🎓 {doc.qualification} • {doc.experienceYears} yrs</p>
              <p>💰 ₹{doc.consultationFee}</p>
            </div>
            <div className="mt-4 flex flex-wrap gap-2 items-center">
              {doc.active && (
                <button onClick={() => handleDelete(doc.id)} className="text-sm text-amber-600 hover:text-amber-800 font-medium">Deactivate</button>
              )}
              <button onClick={() => handleRemove(doc.id)} className="text-sm text-red-600 hover:text-red-800 font-medium">Remove</button>
              
              <label className="text-sm text-blue-600 hover:text-blue-800 font-medium cursor-pointer ml-auto">
                Upload Photo
                <input type="file" accept="image/*" className="hidden" onChange={(e) => handleImageUpload(doc.id, e)} />
              </label>
            </div>
          </div>
        ))}
      </div>

      <Modal isOpen={showModal} onClose={() => setShowModal(false)} title="Add New Doctor" size="lg">
        <form onSubmit={handleAdd} className="space-y-4">
          <div className="grid grid-cols-2 gap-4">
            {[
              { key: 'name', label: 'Full Name', required: true },
              { key: 'email', label: 'Email', type: 'email', required: true },
              { key: 'password', label: 'Password', type: 'text', required: true },
              { key: 'phone', label: 'Phone' },
              { key: 'specialization', label: 'Specialization', required: true },
              { key: 'qualification', label: 'Qualification' },
              { key: 'experienceYears', label: 'Experience (years)', type: 'number' },
              { key: 'consultationFee', label: 'Consultation Fee (₹)', type: 'number', required: true },
            ].map(f => (
              <div key={f.key}>
                <label className="block text-sm font-medium text-gray-600 mb-1">{f.label}</label>
                <input type={f.type || 'text'} required={f.required} value={form[f.key]}
                  onChange={e => setForm({ ...form, [f.key]: e.target.value })} className="input-field" />
              </div>
            ))}
            <div>
              <label className="block text-sm font-medium text-gray-600 mb-1">Department</label>
              <select required value={form.departmentId} onChange={e => setForm({ ...form, departmentId: e.target.value })} className="input-field">
                <option value="">Select</option>
                {departments.map(d => <option key={d.id} value={d.id}>{d.name}</option>)}
              </select>
            </div>
          </div>
          <button type="submit" className="btn-primary w-full">Add Doctor</button>
        </form>
      </Modal>
    </div>
  );
};

export default DoctorManagement;
