export const go = (path) => {
  window.location.hash = path;
};
export const href = (path) => '#' + path;

export function routeInfo() {
  const hash = window.location.hash.slice(1) || '/';
  const i = hash.indexOf('?');
  const path = i === -1 ? hash : hash.slice(0, i);
  return { path, query: new URLSearchParams(i === -1 ? '' : hash.slice(i + 1)) };
}

export function pageNumber(query) {
  const value = Number(query.get('page') || 0);
  return Number.isSafeInteger(value) && value >= 0 ? value : 0;
}

export function afterLogin(query) {
  const next = query.get('next');
  return next?.startsWith('/') && !next.startsWith('//') ? next : '/';
}
