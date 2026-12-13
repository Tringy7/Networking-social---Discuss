import {
  BookOpen,
  BookOpenText,
  BriefcaseBusiness,
  Camera,
  CarFront,
  Clapperboard,
  Code2,
  Cpu,
  Drama,
  FlaskConical,
  Gamepad2,
  Gem,
  Hammer,
  HeartHandshake,
  HeartPulse,
  House,
  Languages,
  Laugh,
  MapPin,
  MessageCircleQuestion,
  Music2,
  Newspaper,
  Palette,
  PawPrint,
  Plane,
  Shapes,
  Sparkles,
  Trophy,
  Utensils,
  Wallet,
  type LucideIcon,
} from 'lucide-react';

export type CommunityCategoryTone = 'pink' | 'orange' | 'teal' | 'blue' | 'green' | 'amber' | 'red';

interface CategoryPresentation {
  icon: LucideIcon;
  tone: CommunityCategoryTone;
}

const CATEGORY_PRESENTATIONS: Array<{ terms: string[]; icon: LucideIcon; tone: CommunityCategoryTone }> = [
  { terms: ['art', 'design', 'thiết kế'], icon: Palette, tone: 'pink' },
  { terms: ['career', 'work', 'nghề nghiệp'], icon: BriefcaseBusiness, tone: 'blue' },
  { terms: ['education', 'learning', 'giáo dục'], icon: BookOpen, tone: 'teal' },
  { terms: ['gaming', 'game', 'games'], icon: Gamepad2, tone: 'orange' },
  { terms: ['programming', 'lập trình'], icon: Code2, tone: 'blue' },
  { terms: ['technology', 'công nghệ'], icon: Cpu, tone: 'teal' },
  { terms: ['science', 'khoa học'], icon: FlaskConical, tone: 'green' },
  { terms: ['anime', 'manga'], icon: Drama, tone: 'pink' },
  { terms: ['movies', 'tv', 'phim'], icon: Clapperboard, tone: 'orange' },
  { terms: ['music', 'âm nhạc'], icon: Music2, tone: 'pink' },
  { terms: ['sports', 'thể thao'], icon: Trophy, tone: 'orange' },
  { terms: ['business', 'finance', 'tài chính'], icon: Wallet, tone: 'green' },
  { terms: ['photography', 'video', 'nhiếp ảnh'], icon: Camera, tone: 'blue' },
  { terms: ['food', 'drink', 'ẩm thực'], icon: Utensils, tone: 'orange' },
  { terms: ['travel', 'du lịch'], icon: Plane, tone: 'teal' },
  { terms: ['health', 'fitness', 'sức khỏe'], icon: HeartPulse, tone: 'green' },
  { terms: ['fashion', 'beauty', 'thời trang'], icon: Sparkles, tone: 'pink' },
  { terms: ['humor', 'memes', 'hài hước'], icon: Laugh, tone: 'orange' },
  { terms: ['news', 'politics', 'tin tức'], icon: Newspaper, tone: 'blue' },
  { terms: ['books', 'writing', 'sách', 'viết'], icon: BookOpenText, tone: 'amber' },
  { terms: ['pets', 'animals', 'thú cưng'], icon: PawPrint, tone: 'green' },
  { terms: ['cars', 'motorcycles', 'xe'], icon: CarFront, tone: 'blue' },
  { terms: ['home', 'garden', 'nhà cửa'], icon: House, tone: 'green' },
  { terms: ['diy', 'crafts', 'thủ công'], icon: Hammer, tone: 'amber' },
  { terms: ['collectibles', 'hobbies', 'sưu tầm'], icon: Gem, tone: 'pink' },
  { terms: ['relationships', 'family', 'gia đình'], icon: HeartHandshake, tone: 'pink' },
  { terms: ['languages', 'culture', 'văn hóa', 'ngôn ngữ'], icon: Languages, tone: 'teal' },
  { terms: ['vietnam', 'local', 'địa phương'], icon: MapPin, tone: 'red' },
  { terms: ['questions', 'stories', 'câu hỏi', 'câu chuyện'], icon: MessageCircleQuestion, tone: 'blue' },
  { terms: ['other', 'khác'], icon: Shapes, tone: 'amber' },
];

export function communityCategoryPresentation(name?: string | null): CategoryPresentation {
  const value = (name || '').toLocaleLowerCase('vi-VN');
  const match = CATEGORY_PRESENTATIONS.find(({ terms }) => terms.some((term) => value.includes(term)));
  return match ?? { icon: Shapes, tone: 'teal' };
}
