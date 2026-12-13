import React from 'react';
import { motion, useReducedMotion } from 'framer-motion';
import { useLocation, useNavigationType } from 'react-router-dom';
import { useSettingsStore } from '../../store/useSettingsStore';

/** Pure GPU opacity cross-fade on forward route change — instant on POP (Back/Forward) to preserve exact state. */
export default function PageTransition({ children, routeKey }: { children: React.ReactNode; routeKey?: string }) {
  const { pathname } = useLocation();
  const navigationType = useNavigationType();
  const reduced = useReducedMotion();
  const intensity = useSettingsStore((state) => state.settings.animationIntensity);
  const quiet = reduced || intensity !== 'full' || navigationType === 'POP';

  return (
    <motion.div
      key={routeKey ?? pathname}
      className="route-content"
      initial={quiet ? false : { opacity: 0 }}
      animate={{ opacity: 1 }}
      transition={{ duration: quiet ? 0 : 0.18, ease: [0.22, 1, 0.36, 1] }}
    >
      {children}
    </motion.div>
  );
}
