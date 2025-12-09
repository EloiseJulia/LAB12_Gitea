import { Layout as AntLayout, Menu, Button, Space, Typography } from 'antd';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';

const { Header, Content } = AntLayout;
const { Title } = Typography;

const menuItems = [
  { key: 'restaurants', label: <Link to="/">Restaurants</Link> },
  { key: 'reservations', label: <Link to="/reservations">My Reservations</Link> },
];

export const Layout = ({ children }: { children: React.ReactNode }) => {
  const location = useLocation();
  const navigate = useNavigate();
  const { token, user, logout } = useAuth();

  const selectedKey = location.pathname.startsWith('/reservations') ? 'reservations' : 'restaurants';

  return (
    <AntLayout style={{ minHeight: '100vh' }}>
      <Header
        style={{
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'space-between',
          paddingInline: 24,
        }}
      >
        <Space align="center">
          <Title level={4} style={{ color: 'white', margin: 0 }}>
            Dumpling House Reservations
          </Title>
          <Menu
            mode="horizontal"
            selectedKeys={[selectedKey]}
            items={menuItems}
            theme="dark"
            style={{ border: 'none' }}
          />
        </Space>
        <Space>
          {token ? (
            <>
              <span style={{ color: 'white' }}>
                {user?.username ?? 'User'} {user?.role ? `(${user.role})` : ''}
              </span>
              <Button onClick={() => logout()}>Logout</Button>
            </>
          ) : (
            <Button type="primary" onClick={() => navigate('/login')}>
              Login / Register
            </Button>
          )}
        </Space>
      </Header>
      <Content style={{ padding: 24, maxWidth: 1200, margin: '0 auto', width: '100%' }}>{children}</Content>
    </AntLayout>
  );
};

