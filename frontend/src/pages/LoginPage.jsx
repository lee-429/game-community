import { api } from '../api/client.js';
import { afterLogin, go } from '../routes/navigation.js';
import AuthForm from '../components/AuthForm.jsx';

export default function LoginPage({ query, onLogin }) {
  const next = afterLogin(query);
  async function signIn(fields) {
    const session = await api('/auth/login', { method: 'POST', body: fields, anonymous: true });
    onLogin(session);
    go(next);
  }
  return <AuthForm next={next} registered={query.get('registered') === '1'} onSubmit={signIn} />;
}
