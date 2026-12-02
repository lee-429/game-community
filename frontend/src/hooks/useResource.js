import { useEffect, useState } from 'react';
import { api } from '../api/client.js';

// Keep an earlier page's in-flight response from replacing the current page.
export function useResource(path) {
  const [version, setVersion] = useState(0);
  const [result, setResult] = useState({});
  const key = path + '|' + version;
  useEffect(() => {
    if (!path) return;
    const ctl = new AbortController();
    api(path, { signal: ctl.signal })
      .then((data) => {
        if (!ctl.signal.aborted) setResult({ key, path, data });
      })
      .catch((error) => {
        if (!ctl.signal.aborted) setResult({ key, path, error });
      });
    return () => ctl.abort();
  }, [path, key]);
  const hasResult =
    path && result.path === path && (result.key === key || result.data !== undefined);
  return {
    ...(hasResult ? result : {}),
    loading: Boolean(path && !hasResult),
    refreshing: Boolean(path && result.key !== key),
    reload: () => setVersion((v) => v + 1),
  };
}
