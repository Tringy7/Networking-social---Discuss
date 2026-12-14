import { useEffect, useLayoutEffect, useRef } from 'react';
import { useLocation, useNavigationType } from 'react-router-dom';

const scrollPositionsByKey = new Map<string, number>();
const scrollPositionsByUrl = new Map<string, number>();

const MAX_STORED_ENTRIES = 120;

function rememberPosition(map: Map<string, number>, key: string, y: number) {
  if (map.has(key)) map.delete(key);
  map.set(key, y);
  if (map.size > MAX_STORED_ENTRIES) {
    const oldest = map.keys().next().value;
    if (oldest !== undefined) map.delete(oldest);
  }
}

/**
 * Continuously records window.scrollY per route entry and restores the exact
 * scroll position synchronously on back/forward (POP) navigation.
 */
export default function ScrollPositionManager() {
  const { key, pathname, search } = useLocation();
  const navigationType = useNavigationType();
  const urlKey = `${pathname}${search}`;
  const activeRouteRef = useRef({ key, urlKey });
  const prevPathnameRef = useRef(pathname);

  useEffect(() => {
    if (!('scrollRestoration' in window.history)) return;
    const previous = window.history.scrollRestoration;
    window.history.scrollRestoration = 'manual';
    return () => {
      window.history.scrollRestoration = previous;
    };
  }, []);

  useEffect(() => {
    const recordScroll = () => {
      const y = window.scrollY;
      const current = activeRouteRef.current;
      rememberPosition(scrollPositionsByKey, current.key, y);
      rememberPosition(scrollPositionsByUrl, current.urlKey, y);
    };

    window.addEventListener('scroll', recordScroll, { passive: true });
    return () => window.removeEventListener('scroll', recordScroll);
  }, []);

  useLayoutEffect(() => {
    const prevPathname = prevPathnameRef.current;
    const pathnameChanged = prevPathname !== pathname;
    prevPathnameRef.current = pathname;
    activeRouteRef.current = { key, urlKey };

    if (navigationType === 'POP') {
      const savedY = scrollPositionsByKey.get(key) ?? scrollPositionsByUrl.get(urlKey);
      if (savedY !== undefined) {
        window.scrollTo({ top: savedY, behavior: 'instant' });
        if (document.documentElement.scrollHeight < savedY + window.innerHeight) {
          let attempts = 0;
          let frameId = 0;
          const retryScroll = () => {
            window.scrollTo({ top: savedY, behavior: 'instant' });
            attempts += 1;
            if (attempts < 4 && document.documentElement.scrollHeight < savedY + window.innerHeight) {
              frameId = window.requestAnimationFrame(retryScroll);
            }
          };
          frameId = window.requestAnimationFrame(retryScroll);
          return () => window.cancelAnimationFrame(frameId);
        }
      }
      return;
    }

    // For fresh PUSH navigations to a different pathname, start cleanly at top
    // unless switching in-place within /explore categories or /settings tabs.
    const wasExplore = prevPathname === '/explore' || prevPathname.startsWith('/explore/');
    const isExplore = pathname === '/explore' || pathname.startsWith('/explore/');
    const wasSettings = prevPathname === '/settings' || prevPathname.startsWith('/settings/');
    const isSettings = pathname === '/settings' || pathname.startsWith('/settings/');
    if (pathnameChanged && navigationType === 'PUSH' && !(wasExplore && isExplore) && !(wasSettings && isSettings)) {
      window.scrollTo({ top: 0, behavior: 'instant' });
    }
  }, [key, pathname, search, urlKey, navigationType]);

  return null;
}
