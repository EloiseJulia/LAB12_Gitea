import { createContext, useContext, useEffect, useMemo, useState } from 'react';
import type { ReactNode } from 'react';
import { message } from 'antd';

type AuthState = {
  token: string | null;
  user?: { username?: string; role?: string; customerId?: number };
};

type AuthContextType = AuthState & {
  login: (token: string, user?: AuthState['user']) => void;
  logout: () => void;
};

const AuthContext = createContext<AuthContextType | undefined>(undefined);

const STORAGE_KEY = 'reservation_auth';

export const AuthProvider = ({ children }: { children: ReactNode }) => {
  const [state, setState] = useState<AuthState>(() => {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      return raw ? JSON.parse(raw) : { token: null };
    } catch {
      return { token: null };
    }
  });

  useEffect(() => {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
  }, [state]);

  const login = (token: string, user?: AuthState['user']) => {
    setState({ token, user });
    message.success('Login success');
  };

  const logout = () => {
    setState({ token: null, user: undefined });
    message.info('Logged out');
  };

  const value = useMemo(
    () => ({
      token: state.token,
      user: state.user,
      login,
      logout,
    }),
    [state.token, state.user],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
};

export const useAuth = () => {
  const ctx = useContext(AuthContext);
  if (!ctx) {
    throw new Error('useAuth must be used within AuthProvider');
  }
  return ctx;
};

