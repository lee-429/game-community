import { useAction } from '../hooks/useAction.js';
import { ErrorText } from '../components/Feedback.jsx';
import { href } from '../routes/navigation.js';

export default function AuthForm({ register = false, registered = false, next, onSubmit }) {
  const action = useAction();
  function submit(event) {
    event.preventDefault();
    const fields = Object.fromEntries(new FormData(event.currentTarget));
    action.run(() => onSubmit(fields));
  }
  return (
    <div className="form-card narrow">
      <h1>{register ? '회원가입' : '로그인'}</h1>
      {registered && (
        <p role="status" className="notice">
          가입이 완료되었습니다. 이메일로 로그인해 주세요.
        </p>
      )}
      <form className="form" onSubmit={submit}>
        <label>
          이메일
          <input name="email" type="email" maxLength={254} required autoComplete="email" />
        </label>
        {register && (
          <label>
            닉네임
            <input name="nickname" minLength={2} maxLength={30} required autoComplete="nickname" />
          </label>
        )}
        <label>
          비밀번호
          <input
            name="password"
            type="password"
            minLength={register ? 8 : undefined}
            required
            autoComplete={register ? 'new-password' : 'current-password'}
          />
          {register && <small>8자 이상, UTF-8 기준 최대 72바이트</small>}
        </label>
        <ErrorText error={action.error} />
        <button className="button primary" disabled={action.busy}>
          {action.busy ? '처리 중…' : register ? '회원가입' : '로그인'}
        </button>
      </form>
      <a
        className="text-link"
        href={href((register ? '/login' : '/register') + '?next=' + encodeURIComponent(next))}
      >
        {register ? '기존 계정으로 로그인' : '새 계정 만들기'}
      </a>
    </div>
  );
}
