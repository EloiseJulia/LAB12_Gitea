import { useEffect, useState } from 'react';
import { Card, Table, Button, message, Spin } from 'antd';
import { reservationsApi } from '../services/api';
import type { Reservation } from '../types/api';
import { useAuth } from '../contexts/AuthContext';
import { useNavigate } from 'react-router-dom';

type Row = Reservation & { key: number };

export const ReservationsPage = () => {
  const { token, user } = useAuth();
  const navigate = useNavigate();
  const [loading, setLoading] = useState(false);
  const [data, setData] = useState<Row[]>([]);

  const load = async () => {
    if (!token || !user?.customerId) {
      message.info('Please login to view reservations');
      navigate('/login');
      return;
    }
    try {
      setLoading(true);
      const res = await reservationsApi.byCustomer(user.customerId);
      const rows = (res.data as Reservation[]).map((r) => ({ ...r, key: r.id }));
      setData(rows);
    } catch (e: any) {
      const msg = e?.response?.data?.message ?? 'Failed to load reservations';
      message.error(msg);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const cancel = async (id: number) => {
    try {
      await reservationsApi.cancel(id);
      message.success('Reservation cancelled');
      load();
    } catch (e: any) {
      const msg = e?.response?.data?.message ?? 'Cancel failed';
      message.error(msg);
    }
  };

  const columns = [
    { title: 'Restaurant', dataIndex: 'restaurantId', key: 'restaurantId' },
    { title: 'Table', dataIndex: 'tableId', key: 'tableId' },
    { title: 'Date', dataIndex: 'reservationDate', key: 'reservationDate' },
    { title: 'Time', dataIndex: 'startTime', key: 'startTime' },
    { title: 'Status', dataIndex: 'status', key: 'status' },
    {
      title: 'Actions',
      key: 'actions',
      render: (_: any, record: Reservation) => (
        <Button danger onClick={() => cancel(record.id)}>
          Cancel
        </Button>
      ),
    },
  ];

  return (
    <Card title="My Reservations">
      {loading ? (
        <div style={{ textAlign: 'center', padding: 24 }}>
          <Spin />
        </div>
      ) : (
        <Table columns={columns} dataSource={data} pagination={{ pageSize: 10 }} />
      )}
    </Card>
  );
};

