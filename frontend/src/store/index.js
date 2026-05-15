/**
 * REDUX STORE CONFIGURATION
 * Combines all slices and configures the Redux store.
 */
import { configureStore } from '@reduxjs/toolkit';
import authReducer from './slices/authSlice';
import appointmentReducer from './slices/appointmentSlice';
import doctorReducer from './slices/doctorSlice';
import departmentReducer from './slices/departmentSlice';
import patientReducer from './slices/patientSlice';
import paymentReducer from './slices/paymentSlice';

const store = configureStore({
  reducer: {
    auth: authReducer,
    appointments: appointmentReducer,
    doctors: doctorReducer,
    departments: departmentReducer,
    patients: patientReducer,
    payments: paymentReducer,
  },
});

export default store;
