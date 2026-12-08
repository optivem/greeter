import { useState, type FormEvent } from 'react';
import { useTranslation } from 'react-i18next';
import { Notification } from '../components/Notification';
import { useNotificationContext } from '../contexts/useNotificationContext';
import { greet } from '../services/greeting-service';

/** The greeting page: a user id input, a Greet button, and the result as a notification. */
export function Greeting() {
  const { t } = useTranslation();
  const { successMessage, error, notificationId, setSuccess, handleResult } = useNotificationContext();
  const [userId, setUserId] = useState('');

  const handleSubmit = async (event: FormEvent) => {
    event.preventDefault();
    // An empty id would call /api/greetings/ (no id), so it gets the backend's userId validation error here.
    if (userId.trim() === '') {
      handleResult({
        success: false,
        error: {
          message: t('errors.validation'),
          fieldErrors: [`userId: ${t('greeting.userIdInvalid')}`],
        },
      }, () => undefined);
      return;
    }
    const result = await greet(userId);
    handleResult(result, (data) => setSuccess(data.message));
  };

  return (
    <main className="greeting container">
      <h1>{t('greeting.title')}</h1>
      <form className="greeting-form" onSubmit={(e) => void handleSubmit(e)}>
        <input
          type="text"
          className="form-control"
          aria-label={t('greeting.userId')}
          value={userId}
          onChange={(e) => setUserId(e.target.value)}
        />
        <button type="submit" className="btn btn-primary" aria-label={t('greeting.greet')}>
          {t('greeting.greet')}
        </button>
      </form>
      <Notification successMessage={successMessage} error={error} notificationId={notificationId} />
    </main>
  );
}
