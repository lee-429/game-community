import { api } from '../api/client.js';
import { afterLogin, go } from '../routes/navigation.js';
import AuthForm from '../components/AuthForm.jsx';

export default function SignupPage({ query }) {
  const next = afterLogin(query);
  async function signUp(fields) {
    if (new TextEncoder().encode(fields.password).length > 72) {
      throw new Error('비밀번호는 UTF-8 기준 72바이트까지 입력할 수 있습니다.');
    }
    await api('/auth/register', { method: 'POST', body: fields, anonymous: true });
    go('/login?registered=1&next=' + encodeURIComponent(next));
  }
  return <AuthForm register next={next} onSubmit={signUp} />;
}
