import { useEffect, useMemo, useState } from 'react';
import { Table, Card, Modal, Descriptions, Button, Space, message, Spin } from 'antd';
import { useNavigate, useParams } from 'react-router-dom';
import { restaurantsApi } from '../services/api';
import type { Restaurant } from '../types/api';
import { ReservationForm } from '../components/ReservationForm';
import { useAuth } from '../contexts/AuthContext';

type RestaurantRow = Restaurant & { key: number };

export const RestaurantsPage = () => {
  const [loading, setLoading] = useState(false);
  const [data, setData] = useState<RestaurantRow[]>([]);
  const [selected, setSelected] = useState<Restaurant | null>(null);
  const [showReserve, setShowReserve] = useState(false);
  const { id } = useParams<{ id: string }>();
  const { token, user } = useAuth();
  const navigate = useNavigate();

  const fetchData = async () => {
    try {
      setLoading(true);
      const res = await restaurantsApi.list();
      const rows = (res.data as Restaurant[]).map((r) => ({ ...r, key: r.id }));
      setData(rows);
      if (id) {
        const target = rows.find((r) => r.id === Number(id));
        if (target) {
          setSelected(target);
        }
      }
    } catch (e: any) {
      const msg = e?.response?.data?.message ?? 'Failed to load restaurants';
      message.error(msg);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchData();
  }, []);

  const columns = useMemo(
    () => [
      { title: 'Name', dataIndex: 'name', key: 'name' },
      { title: 'City', dataIndex: 'city', key: 'city' },
      { title: 'Address', dataIndex: 'address', key: 'address' },
      {
        title: 'Actions',
        key: 'actions',
        render: (_: any, record: Restaurant) => (
          <Space>
            <Button onClick={() => setSelected(record)}>Details</Button>
            <Button type="primary" onClick={() => handleReserve(record)}>
              Reserve
            </Button>
          </Space>
        ),
      },
    ],
    [],
  );

  const handleReserve = (restaurant: Restaurant) => {
    if (!token) {
      message.info('Please login first');
      navigate('/login');
      return;
    }
    setSelected(restaurant);
    setShowReserve(true);
  };

  return (
    <Card title="Restaurants">
      {loading ? (
        <div style={{ textAlign: 'center', padding: 24 }}>
          <Spin />
        </div>
      ) : (
        <Table columns={columns} dataSource={data} pagination={{ pageSize: 10 }} />
      )}

      <Modal
        open={!!selected && !showReserve}
        onCancel={() => setSelected(null)}
        onOk={() => setSelected(null)}
        okText="Close"
        title={selected ? selected.name : 'Details'}
      >
        {selected && (
          <Descriptions bordered column={1} size="small">
            <Descriptions.Item label="City">{selected.city ?? '-'}</Descriptions.Item>
            <Descriptions.Item label="Address">{selected.address ?? '-'}</Descriptions.Item>
            <Descriptions.Item label="Phone">{selected.phone ?? '-'}</Descriptions.Item>
            <Descriptions.Item label="Tables">
              {selected.tables?.length
                ? selected.tables.map((t) => `#${t.tableNumber ?? t.id} (cap ${t.capacity})`).join(', ')
                : 'N/A'}
            </Descriptions.Item>
          </Descriptions>
        )}
      </Modal>

      <ReservationForm
        open={showReserve}
        onClose={() => setShowReserve(false)}
        restaurant={selected}
        customerId={user?.customerId ?? null}
        onCreated={fetchData}
      />
    </Card>
  );
};

