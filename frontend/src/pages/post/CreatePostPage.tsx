import { useNavigate, useSearchParams } from 'react-router-dom';
import PostComposer from '../../components/post/PostComposer';
import { Card, CardContent } from '../../components/ui/Card';
import { postPath } from '../../utils/postPath';
import { Check, PenLine, ShieldCheck, Sparkles } from 'lucide-react';

export default function CreatePostPage() {
  const navigate = useNavigate();
  const [params] = useSearchParams();
  const community = params.get('community') || undefined;
  const returnPath = community ? `/c/${encodeURIComponent(community)}` : '/';

  return <section className="post-create-page" aria-labelledby="post-create-title">
    <header className="post-create-heading">
      <span className="post-create-heading-icon"><PenLine size={21} aria-hidden="true" /></span>
      <div><p className="post-create-eyebrow">DISCUSS · CHIA SẺ CÙNG CỘNG ĐỒNG</p>
        <h1 id="post-create-title">Tạo bài viết</h1>
        <p>Chọn cộng đồng, nêu chủ đề và bắt đầu cuộc thảo luận.</p>
      </div>
    </header>
    <div className="post-create-layout">
      <Card className="post-create-card">
        <CardContent className="post-create-content">
          <PostComposer key={community || ''} initialCommunity={community}
            onCancel={() => navigate(returnPath, { replace: true })}
            onSaved={(post) => navigate(postPath(post), { replace: true })} />
        </CardContent>
      </Card>
      <aside className="post-create-guide" aria-label="Gợi ý viết bài">
        <section className="post-create-guide-card">
          <span className="post-create-guide-icon"><Sparkles size={18} aria-hidden="true" /></span>
          <h2>Một bài viết dễ thảo luận</h2>
          <ul>
            <li><span><Check size={13} aria-hidden="true" /></span><div><strong>Tiêu đề rõ ràng</strong><p>Nêu chủ đề chính để mọi người dễ bắt đầu.</p></div></li>
            <li><span><Check size={13} aria-hidden="true" /></span><div><strong>Thêm bối cảnh</strong><p>Chia sẻ điều bạn đã thử hoặc muốn tìm hiểu.</p></div></li>
            <li><span><Check size={13} aria-hidden="true" /></span><div><strong>Chọn đúng cộng đồng</strong><p>Đăng nơi có thành viên cùng mối quan tâm.</p></div></li>
          </ul>
        </section>
        <section className="post-create-guide-note">
          <ShieldCheck size={17} aria-hidden="true" />
          <div><h3>Cùng giữ thảo luận tích cực</h3><p>Đọc nội quy cộng đồng và trao đổi với sự tôn trọng.</p></div>
        </section>
      </aside>
    </div>
  </section>;
}
