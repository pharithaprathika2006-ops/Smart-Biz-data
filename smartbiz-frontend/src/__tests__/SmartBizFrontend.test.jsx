import { describe, expect, it, vi, beforeEach } from 'vitest';
import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import KpiCard from '../components/KpiCard';
import DataTable from '../components/DataTable';
import LoginPage from '../pages/auth/LoginPage';
import RegisterPage from '../pages/auth/RegisterPage';
import { ToastProvider } from '../context/ToastContext';
import { AuthProvider } from '../context/AuthContext';
import { authApi } from '../services/smartbizApi';
import { resolveApiBaseUrl, isLocalhostUrl } from '../services/apiClient';
import { extractErrorMessage } from '../utils/formatters';

vi.mock('../services/smartbizApi', async (importOriginal) => {
  const actual = await importOriginal();
  return {
    ...actual,
    authApi: {
      ...actual.authApi,
      register: vi.fn(),
      login: vi.fn(),
    },
  };
});

describe('SmartBiz Frontend Components', () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  it('renders KPI card with label, value, and meta', () => {
    render(<KpiCard label="Total Revenue" value="$120,000.00" meta="4 WON deals" />);
    expect(screen.getByText('Total Revenue')).toBeInTheDocument();
    expect(screen.getByText('$120,000.00')).toBeInTheDocument();
    expect(screen.getByText('4 WON deals')).toBeInTheDocument();
  });

  it('renders DataTable rows and empty state', () => {
    const columns = [
      { key: 'code', header: 'Code' },
      { key: 'name', header: 'Name' },
    ];
    const { rerender } = render(<DataTable columns={columns} rows={[]} loading={false} />);
    expect(screen.getByText('No records found')).toBeInTheDocument();

    rerender(
      <DataTable
        columns={columns}
        rows={[{ id: 1, code: 'EMP-100', name: 'Priya Nair' }]}
        loading={false}
      />
    );
    expect(screen.getByText('EMP-100')).toBeInTheDocument();
    expect(screen.getByText('Priya Nair')).toBeInTheDocument();
  });

  it('validates empty login form before API submission', () => {
    render(
      <MemoryRouter>
        <ToastProvider>
          <AuthProvider>
            <LoginPage />
          </AuthProvider>
        </ToastProvider>
      </MemoryRouter>
    );

    const submitBtn = screen.getByRole('button', { name: /sign in/i });
    fireEvent.click(submitBtn);

    expect(screen.getByText('Email is required.')).toBeInTheDocument();
    expect(screen.getByText('Password is required.')).toBeInTheDocument();
  });

  it('validates empty and malformed emails on RegisterPage', () => {
    render(
      <MemoryRouter>
        <ToastProvider>
          <AuthProvider>
            <RegisterPage />
          </AuthProvider>
        </ToastProvider>
      </MemoryRouter>
    );

    fireEvent.click(screen.getByRole('button', { name: /register/i }));
    expect(screen.getByText('Email is required.')).toBeInTheDocument();

    fireEvent.change(screen.getByLabelText(/email address/i), { target: { value: 'invalid-email' } });
    fireEvent.click(screen.getByRole('button', { name: /register/i }));
    expect(screen.getByText('Please enter a valid email address.')).toBeInTheDocument();
    expect(authApi.register).not.toHaveBeenCalled();
  });

  it.each([
    'example@gmail.com',
    'example@yahoo.com',
    'example@outlook.com',
    'example@company.com',
  ])('accepts registration with valid email %s', async (email) => {
    authApi.register.mockResolvedValueOnce({
      accessToken: 'jwt-token',
      tokenType: 'Bearer',
      user: { id: 1, fullName: 'Alex Morgan', email, role: 'EMPLOYEE' },
    });

    render(
      <MemoryRouter>
        <ToastProvider>
          <AuthProvider>
            <RegisterPage />
          </AuthProvider>
        </ToastProvider>
      </MemoryRouter>
    );

    fireEvent.change(screen.getByLabelText(/full name/i), { target: { value: 'Alex Morgan' } });
    fireEvent.change(screen.getByLabelText(/email address/i), { target: { value: email } });
    fireEvent.change(screen.getByLabelText(/^password$/i), { target: { value: 'Password123!' } });
    fireEvent.change(screen.getByLabelText(/confirm password/i), { target: { value: 'Password123!' } });
    fireEvent.click(screen.getByRole('button', { name: /register/i }));

    await waitFor(() => {
      expect(authApi.register).toHaveBeenCalledWith({
        fullName: 'Alex Morgan',
        email,
        password: 'Password123!',
      });
    });
  });

  it('displays duplicate email error when backend rejects with 409', async () => {
    authApi.register.mockRejectedValueOnce({
      response: {
        status: 409,
        data: { message: 'This email is already registered.' },
      },
    });

    render(
      <MemoryRouter>
        <ToastProvider>
          <AuthProvider>
            <RegisterPage />
          </AuthProvider>
        </ToastProvider>
      </MemoryRouter>
    );

    fireEvent.change(screen.getByLabelText(/full name/i), { target: { value: 'Alex Morgan' } });
    fireEvent.change(screen.getByLabelText(/email address/i), { target: { value: 'existing@gmail.com' } });
    fireEvent.change(screen.getByLabelText(/^password$/i), { target: { value: 'Password123!' } });
    fireEvent.change(screen.getByLabelText(/confirm password/i), { target: { value: 'Password123!' } });
    fireEvent.click(screen.getByRole('button', { name: /register/i }));

    await waitFor(() => {
      expect(screen.getAllByText('This email is already registered.').length).toBeGreaterThan(0);
    });
  });

  it('normalizes VITE_API_BASE_URL and detects localhost URLs accurately', () => {
    expect(resolveApiBaseUrl(undefined)).toBe('http://localhost:8080/api');
    expect(resolveApiBaseUrl('https://smartbiz-api.example.com')).toBe('https://smartbiz-api.example.com/api');
    expect(resolveApiBaseUrl('https://smartbiz-api.example.com/')).toBe('https://smartbiz-api.example.com/api');
    expect(resolveApiBaseUrl('https://smartbiz-api.example.com/api/')).toBe('https://smartbiz-api.example.com/api');

    expect(isLocalhostUrl('http://localhost:8080/api')).toBe(true);
    expect(isLocalhostUrl('http://127.0.0.1:8080/api')).toBe(true);
    expect(isLocalhostUrl('https://smartbiz-api.example.com/api')).toBe(false);
  });

  it('produces actionable message for Network Error with configured base URL', () => {
    const msg = extractErrorMessage({ message: 'Network Error' });
    expect(msg).toContain('Cannot connect to SmartBiz backend API');
    expect(msg).toContain('http://localhost:8080/api');
  });
});
