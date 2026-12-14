import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { motion, useReducedMotion } from 'framer-motion';
import { Check, Clock3, Plus, X } from 'lucide-react';
import { Community } from '../../types';
import { useAuthStore } from '../../store/useAuthStore';
import { useCommunityStore } from '../../store/useCommunityStore';
import { useSettingsStore } from '../../store/useSettingsStore';
import { useToastStore } from '../../store/useToastStore';
import Button from '../ui/Button';
import Modal from '../ui/Modal';
import CommunityRulesContent from './CommunityRulesContent';

export default function CommunityMembershipButton({ community }: { community: Community }) {
  const navigate = useNavigate();
  const authenticated = useAuthStore((state) => state.isAuthenticated);
  const join = useCommunityStore((state) => state.joinCommunity);
  const leave = useCommunityStore((state) => state.leaveCommunity);
  const withdraw = useCommunityStore((state) => state.withdrawJoinRequest);
  const notify = useToastStore((state) => state.addToast);
  const intensity = useSettingsStore((state) => state.settings.animationIntensity);
  const reduced = useReducedMotion();
  const [pending, setPending] = useState(false);
  const [showRequestDialog, setShowRequestDialog] = useState(false);
  const [acceptedRules, setAcceptedRules] = useState(false);
  const joined = authenticated && community.currentUserRole !== 'NONE';
  const awaitingReview = authenticated && community.joinRequestPending;
  const requiresApproval = community.visibility === 'PRIVATE' || community.requiresJoinApproval;
  const label = joined ? 'Đã tham gia' : awaitingReview ? 'Đang chờ duyệt'
    : requiresApproval ? 'Gửi yêu cầu tham gia' : 'Tham gia';

  const sendJoin = async () => {
    if (pending) return;
    setPending(true);
    try {
      const awaitingApproval = await join(community.name);
      notify(awaitingApproval ? 'Đã gửi yêu cầu tham gia.' : `Chào mừng bạn đến với ${community.displayName}!`, 'success');
      setShowRequestDialog(false);
      setAcceptedRules(false);
    } catch (error) {
      notify(error instanceof Error ? error.message : 'Chưa thể gửi yêu cầu. Bạn thử lại nhé.', 'error');
    } finally { setPending(false); }
  };

  const toggle = async () => {
    if (!authenticated) { notify('Đăng nhập để tham gia cộng đồng nhé.', 'info'); navigate('/login'); return; }
    if (pending) return;
    if (awaitingReview) {
      setPending(true);
      try {
        await withdraw(community.name);
        notify('Đã thu hồi yêu cầu tham gia.', 'info');
      } catch (error) {
        notify(error instanceof Error ? error.message : 'Không thể thu hồi yêu cầu. Bạn thử lại nhé.', 'error');
      } finally { setPending(false); }
      return;
    }
    if (joined) {
      setPending(true);
      try {
        await leave(community.name);
        notify(`Đã rời ${community.displayName}`, 'info');
      } catch (error) {
        notify(error instanceof Error ? error.message : 'Chưa thể cập nhật. Bạn thử lại nhé.', 'error');
      } finally { setPending(false); }
      return;
    }
    if (requiresApproval) {
      setAcceptedRules(false);
      setShowRequestDialog(true);
      return;
    }
    await sendJoin();
  };

  return <>
    <div className="inline-flex items-center gap-2">
      <Button className={`membership-button${joined ? ' is-joined' : ''}`} variant={joined ? 'secondary' : 'outline'} size="sm" isLoading={pending}
        onClick={toggle} disabled={awaitingReview} aria-pressed={joined} aria-label={`${joined ? 'Rời khỏi' : label} cộng đồng ${community.displayName}`}
        leftIcon={joined ? <Check size={14} /> : awaitingReview ? <Clock3 size={14} /> : <Plus size={14} />}>
        <motion.span key={joined ? 'joined' : 'join'} initial={reduced || intensity !== 'full' ? false : { opacity: 0.5 }} animate={{ opacity: 1 }} transition={{ duration: 0.12 }}>{label}</motion.span>
      </Button>
      {awaitingReview && <Button variant="ghost" size="sm" isLoading={pending} disabled={pending}
        onClick={toggle} leftIcon={<X size={14} />} aria-label={`Thu hồi yêu cầu tham gia ${community.displayName}`}>Thu hồi</Button>}
    </div>

    <Modal isOpen={showRequestDialog} onClose={() => { if (!pending) { setShowRequestDialog(false); setAcceptedRules(false); } }}
      title={`Yêu cầu tham gia c/${community.name}`}
      description="Hãy đọc nội quy cộng đồng trước khi gửi yêu cầu."
      maxWidth="2xl" closeDisabled={pending}>
      <div className="space-y-5">
        <div className="max-h-[min(58vh,36rem)] overflow-y-auto rounded-xl border border-[var(--border-color)] bg-[var(--bg-elevated)] p-5 sm:p-6" aria-label="Nội quy cộng đồng">
          <CommunityRulesContent markdown={community.rules} />
        </div>
        <label className="flex items-start gap-3 text-sm leading-6 text-[var(--text-secondary)]">
          <input type="checkbox" checked={acceptedRules} onChange={(event) => setAcceptedRules(event.target.checked)} className="mt-1 accent-[var(--color-orange)]" />
          <span>Tôi đã đọc và đồng ý tuân thủ nội quy cộng đồng.</span>
        </label>
        <div className="flex flex-wrap justify-end gap-2 border-t border-[var(--border-color)] pt-4">
          <Button variant="ghost" size="sm" disabled={pending} onClick={() => { setShowRequestDialog(false); setAcceptedRules(false); }}>Hủy</Button>
          <Button size="sm" isLoading={pending} disabled={!acceptedRules || pending} onClick={() => void sendJoin()} leftIcon={<Check size={15} />}>
            Gửi yêu cầu tham gia
          </Button>
        </div>
      </div>
    </Modal>
  </>;
}
