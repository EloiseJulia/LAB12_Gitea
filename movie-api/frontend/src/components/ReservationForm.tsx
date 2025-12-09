import { Form, InputNumber, DatePicker, TimePicker, Select, Modal, message } from 'antd';
import dayjs from 'dayjs';
import { useState } from 'react';
import type { CreateReservationRequest, DiningTable, Restaurant } from '../types/api';
import { reservationsApi } from '../services/api';

type Props = {
  open: boolean;
  onClose: () => void;
  restaurant: Restaurant | null;
  customerId: number | null;
  onCreated: () => void;
};

export const ReservationForm = ({ open, onClose, restaurant, customerId, onCreated }: Props) => {
  const [submitting, setSubmitting] = useState(false);
  const [form] = Form.useForm();

  const tables: DiningTable[] = restaurant?.tables ?? [];

  const handleSubmit = async (values: any) => {
    if (!restaurant || !customerId) {
      message.error('Login required and restaurant selected');
      return;
    }
    const payload: CreateReservationRequest = {
      restaurantId: restaurant.id,
      tableId: values.tableId,
      customerId,
      reservationDate: values.date.format('YYYY-MM-DD'),
      startTime: values.time.format('HH:mm'),
      guestCount: values.guestCount,
    };
    try {
      setSubmitting(true);
      await reservationsApi.create(payload);
      message.success('Reservation created');
      form.resetFields();
      onCreated();
      onClose();
    } catch (e: any) {
      const msg = e?.response?.data?.message ?? 'Failed to create reservation';
      message.error(msg);
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <Modal
      title={restaurant ? `Reserve at ${restaurant.name}` : 'Reserve'}
      open={open}
      onCancel={onClose}
      onOk={() => form.submit()}
      confirmLoading={submitting}
      okText="Submit"
    >
      <Form layout="vertical" form={form} onFinish={handleSubmit}>
        <Form.Item
          name="tableId"
          label="Table"
          rules={[{ required: true, message: 'Please select a table' }]}
        >
          <Select
            placeholder="Choose a table"
            options={tables.map((t) => ({
              label: `Table ${t.tableNumber ?? t.id} (cap ${t.capacity})`,
              value: t.id,
            }))}
          />
        </Form.Item>
        <Form.Item
          name="guestCount"
          label="Guest Count"
          rules={[{ required: true, message: 'Enter guest count' }]}
        >
          <InputNumber min={1} max={20} style={{ width: '100%' }} />
        </Form.Item>
        <Form.Item name="date" label="Date" rules={[{ required: true, message: 'Select date' }]}>
          <DatePicker style={{ width: '100%' }} disabledDate={(d) => d && d < dayjs().startOf('day')} />
        </Form.Item>
        <Form.Item name="time" label="Start Time" rules={[{ required: true, message: 'Select time' }]}>
          <TimePicker format="HH:mm" style={{ width: '100%' }} minuteStep={15} />
        </Form.Item>
      </Form>
    </Modal>
  );
};

