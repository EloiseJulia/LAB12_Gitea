import { Card, Form, Input, Button, Tabs, message, Space, Typography } from 'antd';
import { useNavigate } from 'react-router-dom';
import { authApi } from '../services/api';
import { useAuth } from '../contexts/AuthContext';

const { Title } = Typography;

export const LoginPage = () => {
  const { login } = useAuth();
  const navigate = useNavigate();

  const handleLogin = async (values: any) => {
    try {
      const { data } = await authApi.login(values);
      login(data.token, { username: data.username, role: data.role, customerId: data.customerId });
      navigate('/');
    } catch (e: any) {
      const msg = e?.response?.data?.message ?? 'Login failed';
      message.error(msg);
    }
  };

  const handleRegister = async (values: any) => {
    try {
      const { data } = await authApi.register(values);
      login(data.token, { username: data.username, role: data.role, customerId: data.customerId });
      navigate('/');
    } catch (e: any) {
      const msg = e?.response?.data?.message ?? 'Register failed';
      message.error(msg);
    }
  };

  return (
    <div style={{ display: 'flex', justifyContent: 'center', marginTop: 32 }}>
      <Card style={{ width: 420 }}>
        <Space direction="vertical" style={{ width: '100%' }}>
          <Title level={4} style={{ marginBottom: 0 }}>
            Login / Register
          </Title>
          <Tabs
            items={[
              {
                key: 'login',
                label: 'Login',
                children: (
                  <Form layout="vertical" onFinish={handleLogin}>
                    <Form.Item name="username" label="Username" rules={[{ required: true }]}>
                      <Input autoComplete="username" />
                    </Form.Item>
                    <Form.Item name="password" label="Password" rules={[{ required: true }]}>
                      <Input.Password autoComplete="current-password" />
                    </Form.Item>
                    <Button type="primary" htmlType="submit" block>
                      Login
                    </Button>
                  </Form>
                ),
              },
              {
                key: 'register',
                label: 'Register',
                children: (
                  <Form layout="vertical" onFinish={handleRegister}>
                    <Form.Item name="username" label="Username" rules={[{ required: true }]}>
                      <Input autoComplete="username" />
                    </Form.Item>
                    <Form.Item name="password" label="Password" rules={[{ required: true, min: 6 }]}>
                      <Input.Password autoComplete="new-password" />
                    </Form.Item>
                    <Form.Item name="fullName" label="Full Name" rules={[{ required: true }]}>
                      <Input />
                    </Form.Item>
                    <Form.Item name="email" label="Email" rules={[{ required: true, type: 'email' }]}>
                      <Input />
                    </Form.Item>
                    <Form.Item name="phone" label="Phone">
                      <Input />
                    </Form.Item>
                    <Button type="primary" htmlType="submit" block>
                      Register
                    </Button>
                  </Form>
                ),
              },
            ]}
          />
        </Space>
      </Card>
    </div>
  );
};

