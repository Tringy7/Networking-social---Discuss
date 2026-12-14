import React, { useEffect, useId, useRef } from 'react';
import { motion, AnimatePresence, useReducedMotion } from 'framer-motion';
import { X } from 'lucide-react';
import { useSettingsStore } from '../../store/useSettingsStore';

interface ModalProps {
  isOpen: boolean;
  onClose: () => void;
  title?: string;
  description?: string;
  children: React.ReactNode;
  maxWidth?: 'sm' | 'md' | 'lg' | 'xl' | '2xl' | '4xl';
  closeDisabled?: boolean;
  placement?: 'center' | 'right';
}

export const Modal: React.FC<ModalProps> = ({
  isOpen,
  onClose,
  title,
  description,
  children,
  maxWidth = 'md',
  closeDisabled = false,
  placement = 'center',
}) => {
  const modalId = useId();
  const dialogRef = useRef<HTMLDivElement>(null);
  const onCloseRef = useRef(onClose);
  const closeDisabledRef = useRef(closeDisabled);
  const systemReducedMotion = useReducedMotion();
  const intensity = useSettingsStore((state) => state.settings.animationIntensity);
  const shouldReduceMotion = systemReducedMotion || intensity !== 'full';
  onCloseRef.current = onClose;
  closeDisabledRef.current = closeDisabled;

  useEffect(() => {
    if (!isOpen) return;
    const previousOverflow = document.body.style.overflow;
    const previouslyFocused = document.activeElement instanceof HTMLElement ? document.activeElement : null;
    const focusFrame = window.requestAnimationFrame(() => dialogRef.current?.focus());

    const handleKeyDown = (e: KeyboardEvent) => {
      // A native image viewer in the top layer owns keyboard interaction while open.
      const nativeDialog = document.querySelector('dialog[open]');
      if (nativeDialog && !dialogRef.current?.contains(nativeDialog)) return;
      if (dialogRef.current?.querySelector('[aria-modal="true"]')) return;
      if (e.key === 'Escape') {
        if (!closeDisabledRef.current) onCloseRef.current();
        return;
      }

      if (e.key !== 'Tab' || !dialogRef.current) return;
      const focusable = Array.from(dialogRef.current.querySelectorAll<HTMLElement>(
        'a[href], button:not(:disabled), input:not(:disabled), select:not(:disabled), textarea:not(:disabled), [tabindex]:not([tabindex="-1"])'
      )).filter((element) => element.getAttribute('aria-hidden') !== 'true' && element.getClientRects().length > 0);
      if (focusable.length === 0) {
        e.preventDefault();
        dialogRef.current.focus();
        return;
      }
      const first = focusable[0];
      const last = focusable[focusable.length - 1];
      if (e.shiftKey && (document.activeElement === first || !dialogRef.current.contains(document.activeElement))) {
        e.preventDefault();
        last.focus();
      } else if (!e.shiftKey && (document.activeElement === last || !dialogRef.current.contains(document.activeElement))) {
        e.preventDefault();
        first.focus();
      }
    };
    document.body.style.overflow = 'hidden';
    window.addEventListener('keydown', handleKeyDown);
    return () => {
      window.cancelAnimationFrame(focusFrame);
      document.body.style.overflow = previousOverflow === 'hidden' ? '' : previousOverflow;
      window.removeEventListener('keydown', handleKeyDown);
      previouslyFocused?.focus();
    };
  }, [isOpen]);

  const maxWidths = {
    sm: 'max-w-sm',
    md: 'max-w-md',
    lg: 'max-w-lg',
    xl: 'max-w-xl',
    '2xl': 'max-w-2xl',
    '4xl': 'max-w-5xl',
  };

  return (
    <AnimatePresence>
      {isOpen && (
        <div className={`fixed inset-0 z-50 flex overflow-y-auto ${placement === 'right' ? 'items-stretch justify-end' : 'items-center justify-center p-4 sm:p-6'}`}>
          {/* Backdrop */}
          <motion.div
            initial={shouldReduceMotion ? false : { opacity: 0 }}
            animate={{ opacity: 1 }}
            exit={{ opacity: 0 }}
            transition={{ duration: shouldReduceMotion ? 0 : 0.16 }}
            onClick={closeDisabled ? undefined : onClose}
            className="fixed inset-0 bg-black/45 dark:bg-black/70"
            aria-hidden="true"
          />

          {/* Modal Content */}
          <motion.div
            role="dialog"
            aria-modal="true"
            ref={dialogRef}
            tabIndex={-1}
            aria-label={title ? undefined : 'Hộp thoại'}
            aria-labelledby={title ? `${modalId}-title` : undefined}
            aria-describedby={description ? `${modalId}-description` : undefined}
            initial={shouldReduceMotion ? false : placement === 'right' ? { opacity: 0, x: 32 } : { opacity: 0, scale: 0.95, y: 10 }}
            animate={{ opacity: 1, scale: 1, x: 0, y: 0 }}
            exit={{ opacity: 0, ...(placement === 'right' ? { x: 32 } : { scale: 0.98, y: 6 }), transition: { duration: shouldReduceMotion ? 0 : 0.16 } }}
            transition={{ duration: shouldReduceMotion ? 0 : 0.2 }}
            className={`relative w-full ${maxWidths[maxWidth]} ${placement === 'right' ? 'h-dvh' : 'max-h-[min(calc(100dvh-3rem),48rem)] rounded-[var(--radius-panel)]'} overflow-y-auto overscroll-contain bg-[var(--bg-surface)] border border-[var(--border-color)] text-[var(--text-primary)] shadow-[var(--surface-shadow)] p-4 sm:p-6 text-left z-10`}
          >
            <div className="flex items-start justify-between gap-4 mb-4">
              <div>
                {title && <h3 id={`${modalId}-title`} className="text-lg font-semibold text-[var(--text-primary)]">{title}</h3>}
                {description && <p id={`${modalId}-description`} className="text-sm text-[var(--text-secondary)] mt-1">{description}</p>}
              </div>
              <button
                type="button"
                disabled={closeDisabled}
                onClick={onClose}
                className="modal-close p-2 rounded-[var(--radius-control)] text-[var(--text-muted)] hover:text-[var(--text-primary)] hover:bg-[var(--bg-hover)] transition-colors cursor-pointer disabled:opacity-50 disabled:cursor-wait focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[var(--color-orange-ink)]"
                aria-label="Đóng"
              >
                <X className="w-4 h-4" />
              </button>
            </div>
            <div className="min-w-0">{children}</div>
          </motion.div>
        </div>
      )}
    </AnimatePresence>
  );
};

export default Modal;
