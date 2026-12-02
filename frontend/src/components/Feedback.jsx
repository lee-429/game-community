export function State({ resource, children }) {
  if (resource.error)
    return (
      <div className="state" role="alert">
        <p>{resource.error.message}</p>
        <button className="button ghost" onClick={resource.reload}>
          다시 시도
        </button>
      </div>
    );
  if (resource.loading || resource.data === undefined)
    return (
      <div className="state" role="status">
        불러오는 중…
      </div>
    );
  return children(resource.data);
}

export function Empty({ children }) {
  return <div className="state">{children}</div>;
}

export function ErrorText({ error }) {
  return error ? (
    <p className="form-error" role="alert">
      {error.message || error}
    </p>
  ) : null;
}
