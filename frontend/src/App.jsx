import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { Provider } from 'react-redux';
import { Toaster } from 'react-hot-toast';
import store from './store';
import ProtectedRoute from './routes/ProtectedRoute';
import DashboardLayout from './layouts/DashboardLayout';

// Auth Pages
import LoginPage from './pages/auth/LoginPage';
import RegisterPage from './pages/auth/RegisterPage';

// Patient Pages
import PatientDashboard from './pages/patient/PatientDashboard';
import BookAppointment from './pages/patient/BookAppointment';
import MyAppointments from './pages/patient/MyAppointments';
import PatientProfile from './pages/patient/PatientProfile';
import PaymentHistory from './pages/patient/PaymentHistory';
import MedicalRecords from './pages/patient/MedicalRecords';

// Doctor Pages
import DoctorDashboard from './pages/doctor/DoctorDashboard';
import DoctorAppointments from './pages/doctor/DoctorAppointments';
import ManageAvailability from './pages/doctor/ManageAvailability';
import AddPrescription from './pages/doctor/AddPrescription';
import PatientHistoryPage from './pages/doctor/PatientHistory';

// Admin Pages
import AdminDashboard from './pages/admin/AdminDashboard';
import DoctorManagement from './pages/admin/DoctorManagement';
import DepartmentManagement from './pages/admin/DepartmentManagement';
import PatientManagement from './pages/admin/PatientManagement';
import AppointmentMonitoring from './pages/admin/AppointmentMonitoring';
import PaymentManagement from './pages/admin/PaymentManagement';
import Reports from './pages/admin/Reports';

// Icons for sidebar menus
import { HiHome, HiCalendar, HiClipboardList, HiUser, HiCurrencyRupee, HiDocumentText,
         HiClock, HiPencilAlt, HiUsers, HiOfficeBuilding, HiUserGroup, HiChartBar, HiEye } from 'react-icons/hi';

// Sidebar menu configs
const patientMenu = [
  { path: '/patient', label: 'Dashboard', icon: HiHome },
  { path: '/patient/book', label: 'Book Appointment', icon: HiCalendar },
  { path: '/patient/appointments', label: 'My Appointments', icon: HiClipboardList },
  { path: '/patient/profile', label: 'My Profile', icon: HiUser },
  { path: '/patient/payments', label: 'Payments', icon: HiCurrencyRupee },
  { path: '/patient/records', label: 'Medical Records', icon: HiDocumentText },
];

const doctorMenu = [
  { path: '/doctor', label: 'Dashboard', icon: HiHome },
  { path: '/doctor/appointments', label: 'Appointments', icon: HiCalendar },
  { path: '/doctor/availability', label: 'Availability', icon: HiClock },
  { path: '/doctor/prescriptions', label: 'Add Prescription', icon: HiPencilAlt },
  { path: '/doctor/patients', label: 'Patient History', icon: HiUsers },
];

const adminMenu = [
  { path: '/admin', label: 'Dashboard', icon: HiHome },
  { path: '/admin/doctors', label: 'Doctors', icon: HiUsers },
  { path: '/admin/departments', label: 'Departments', icon: HiOfficeBuilding },
  { path: '/admin/patients', label: 'Patients', icon: HiUserGroup },
  { path: '/admin/appointments', label: 'Appointments', icon: HiEye },
  { path: '/admin/payments', label: 'Payments', icon: HiCurrencyRupee },
  { path: '/admin/reports', label: 'Reports', icon: HiChartBar },
];

function App() {
  return (
    <Provider store={store}>
      <BrowserRouter>
        <Toaster position="top-right" toastOptions={{
          duration: 3000,
          style: { borderRadius: '12px', background: '#1e1b4b', color: '#fff', fontSize: '14px' },
        }} />

        <Routes>
          {/* Public Routes */}
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />
          <Route path="/" element={<Navigate to="/login" replace />} />

          {/* Patient Routes */}
          <Route path="/patient" element={
            <ProtectedRoute allowedRoles={['ROLE_PATIENT']}>
              <DashboardLayout menuItems={patientMenu} title="Patient Panel" />
            </ProtectedRoute>
          }>
            <Route index element={<PatientDashboard />} />
            <Route path="book" element={<BookAppointment />} />
            <Route path="appointments" element={<MyAppointments />} />
            <Route path="profile" element={<PatientProfile />} />
            <Route path="payments" element={<PaymentHistory />} />
            <Route path="records" element={<MedicalRecords />} />
          </Route>

          {/* Doctor Routes */}
          <Route path="/doctor" element={
            <ProtectedRoute allowedRoles={['ROLE_DOCTOR']}>
              <DashboardLayout menuItems={doctorMenu} title="Doctor Panel" />
            </ProtectedRoute>
          }>
            <Route index element={<DoctorDashboard />} />
            <Route path="appointments" element={<DoctorAppointments />} />
            <Route path="availability" element={<ManageAvailability />} />
            <Route path="prescriptions" element={<AddPrescription />} />
            <Route path="patients" element={<PatientHistoryPage />} />
          </Route>

          {/* Admin Routes */}
          <Route path="/admin" element={
            <ProtectedRoute allowedRoles={['ROLE_ADMIN']}>
              <DashboardLayout menuItems={adminMenu} title="Admin Panel" />
            </ProtectedRoute>
          }>
            <Route index element={<AdminDashboard />} />
            <Route path="doctors" element={<DoctorManagement />} />
            <Route path="departments" element={<DepartmentManagement />} />
            <Route path="patients" element={<PatientManagement />} />
            <Route path="appointments" element={<AppointmentMonitoring />} />
            <Route path="payments" element={<PaymentManagement />} />
            <Route path="reports" element={<Reports />} />
          </Route>

          {/* 404 fallback */}
          <Route path="*" element={<Navigate to="/login" replace />} />
        </Routes>
      </BrowserRouter>
    </Provider>
  );
}

export default App;
