/**
 * PROTECTED ROUTE COMPONENT
 * Prevents unauthorized access to role-specific pages.
 *
 * HOW IT WORKS:
 * 1. Checks if user is logged in (token exists in Redux store)
 * 2. If not logged in → redirect to /login
 * 3. If logged in but wrong role → redirect to their own dashboard
 * 4. If logged in with correct role → render the child component
 */
import { useSelector } from 'react-redux';
import { Navigate } from 'react-router-dom';

const ProtectedRoute = ({ children, allowedRoles }) => {
  const { user, token } = useSelector((state) => state.auth);

  // Not authenticated — redirect to login
  if (!token || !user) {
    return <Navigate to="/login" replace />;
  }

  // Check if user's role is in the allowed roles list
  if (allowedRoles && !allowedRoles.includes(user.role)) {
    // Redirect to their own dashboard based on role
    const dashboardMap = {
      ROLE_ADMIN: '/admin',
      ROLE_DOCTOR: '/doctor',
      ROLE_PATIENT: '/patient',
    };
    return <Navigate to={dashboardMap[user.role] || '/login'} replace />;
  }

  return children;
};

export default ProtectedRoute;
