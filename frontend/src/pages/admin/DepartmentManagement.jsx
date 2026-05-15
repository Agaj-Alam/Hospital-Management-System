import { useEffect, useState } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { fetchDepartments, addDepartment, deleteDepartment } from '../../store/slices/departmentSlice';
import Modal from '../../components/Modal';
import LoadingSpinner from '../../components/LoadingSpinner';
import toast from 'react-hot-toast';

const DepartmentManagement = () => {
  const dispatch = useDispatch();
  const { list, loading } = useSelector(s => s.departments);
  const [showModal, setShowModal] = useState(false);
  const [form, setForm] = useState({ name: '', description: '' });

  useEffect(() => { dispatch(fetchDepartments()); }, [dispatch]);

  const handleAdd = async (e) => {
    e.preventDefault();
    const r = await dispatch(addDepartment(form));
    if (addDepartment.fulfilled.match(r)) { toast.success('Department added!'); setShowModal(false); setForm({ name: '', description: '' }); }
    else toast.error(r.payload || 'Failed');
  };

  const handleDelete = async (id) => {
    if (!confirm('Deactivate this department?')) return;
    const r = await dispatch(deleteDepartment(id));
    if (deleteDepartment.fulfilled.match(r)) toast.success('Department deactivated');
  };

  if (loading) return <LoadingSpinner />;

  return (
    <div className="space-y-6">
      <div className="flex justify-between items-center">
        <h1 className="text-2xl font-bold text-gray-800">Department Management</h1>
        <button onClick={() => setShowModal(true)} className="btn-primary">+ Add Department</button>
      </div>

      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
        {list.map(dept => (
          <div key={dept.id} className="card">
            <div className="flex justify-between items-start">
              <div>
                <h3 className="font-bold text-gray-800 text-lg">{dept.name}</h3>
                <p className="text-sm text-gray-500 mt-1">{dept.description}</p>
              </div>
              <span className={`px-2 py-0.5 text-xs rounded-full ${dept.active ? 'bg-emerald-100 text-emerald-700' : 'bg-red-100 text-red-700'}`}>
                {dept.active ? 'Active' : 'Inactive'}
              </span>
            </div>
            <div className="mt-4 flex justify-between items-center">
              <p className="text-sm text-primary-600 font-medium">{dept.doctorCount} doctors</p>
              <button onClick={() => handleDelete(dept.id)} className="text-sm text-red-500 hover:text-red-700">Deactivate</button>
            </div>
          </div>
        ))}
      </div>

      <Modal isOpen={showModal} onClose={() => setShowModal(false)} title="Add Department">
        <form onSubmit={handleAdd} className="space-y-4">
          <input type="text" required value={form.name} onChange={e => setForm({ ...form, name: e.target.value })}
            className="input-field" placeholder="Department Name" />
          <textarea value={form.description} onChange={e => setForm({ ...form, description: e.target.value })}
            className="input-field" rows="3" placeholder="Description" />
          <button type="submit" className="btn-primary w-full">Add Department</button>
        </form>
      </Modal>
    </div>
  );
};

export default DepartmentManagement;
