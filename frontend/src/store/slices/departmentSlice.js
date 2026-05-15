import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import { publicAPI, adminAPI } from '../../api/endpoints';

export const fetchDepartments = createAsyncThunk('departments/fetchAll', async (_, { rejectWithValue }) => {
  try { return (await publicAPI.getDepartments()).data; } catch (e) { return rejectWithValue(e.response?.data?.message); }
});

export const addDepartment = createAsyncThunk('departments/add', async (data, { rejectWithValue }) => {
  try { return (await adminAPI.addDepartment(data)).data; } catch (e) { return rejectWithValue(e.response?.data?.message); }
});

export const updateDepartment = createAsyncThunk('departments/update', async ({ id, data }, { rejectWithValue }) => {
  try { return (await adminAPI.updateDepartment(id, data)).data; } catch (e) { return rejectWithValue(e.response?.data?.message); }
});

export const deleteDepartment = createAsyncThunk('departments/delete', async (id, { rejectWithValue }) => {
  try { await adminAPI.deleteDepartment(id); return id; } catch (e) { return rejectWithValue(e.response?.data?.message); }
});

const departmentSlice = createSlice({
  name: 'departments',
  initialState: { list: [], loading: false, error: null },
  reducers: {},
  extraReducers: (builder) => {
    builder
      .addCase(fetchDepartments.pending, (state) => { state.loading = true; })
      .addCase(fetchDepartments.fulfilled, (state, action) => { state.loading = false; state.list = action.payload; })
      .addCase(fetchDepartments.rejected, (state, action) => { state.loading = false; state.error = action.payload; })
      .addCase(addDepartment.fulfilled, (state, action) => { state.list.push(action.payload); })
      .addCase(updateDepartment.fulfilled, (state, action) => {
        const idx = state.list.findIndex(d => d.id === action.payload.id);
        if (idx !== -1) state.list[idx] = action.payload;
      })
      .addCase(deleteDepartment.fulfilled, (state, action) => {
        state.list = state.list.filter(d => d.id !== action.payload);
      });
  },
});

export default departmentSlice.reducer;
