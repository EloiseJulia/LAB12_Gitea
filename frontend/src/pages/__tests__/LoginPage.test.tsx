import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { vi } from 'vitest';
import LoginPage from '../LoginPage';

test('submits credentials and shows success message', async () => {
    const onLogin = vi.fn().mockResolvedValue(undefined);
    render(<LoginPage onLogin={onLogin} loading={false} error={null} />);

    const submit = screen.getByRole('button', { name: /sign in/i });
    const user = userEvent.setup();
    await user.click(submit);

    expect(onLogin).toHaveBeenCalledWith('user', 'password');
    expect(await screen.findByText(/Signed in\. Token saved\./i)).toBeInTheDocument();
});
