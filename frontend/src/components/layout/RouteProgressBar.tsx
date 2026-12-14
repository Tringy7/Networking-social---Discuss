import { useEffect, useRef, useState } from 'react';
import { useLocation, useNavigationType } from 'react-router-dom';
import { useReducedMotion } from 'framer-motion';
import { useSettingsStore } from '../../store/useSettingsStore';

/** Fixed 2.5px GPU-accelerated top progress bar on navigation — zero layout shift. */
export default function RouteProgressBar() {
  const { pathname, search } = useLocation();
  const navigationType = useNavigationType();
  const reduced = useReducedMotion();
  const intensity = useSettingsStore((state) => state.settings.animationIntensity);
  const quiet = reduced || intensity !== 'full';
  const isFirst = useRef(true);
  const [phase, setPhase] = useState<'idle' | 'start' | 'done'>('idle');

  useEffect(() => {
    if (isFirst.current) {
      isFirst.current = false;
      return;
    }
    if (quiet || navigationType === 'POP') return;

    setPhase('start');
    const finishTimer = window.setTimeout(() => setPhase('done'), 160);
    const resetTimer = window.setTimeout(() => setPhase('idle'), 380);
    return () => {
      window.clearTimeout(finishTimer);
      window.clearTimeout(resetTimer);
    };
  }, [pathname, search, quiet, navigationType]);

  if (phase === 'idle') return null;

  return (
    <div className="route-progress-track" aria-hidden="true">
      <div className={`route-progress-bar is-${phase}`} />
    </div>
  );
}
