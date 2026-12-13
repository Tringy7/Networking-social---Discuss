import PageHeader from '../../components/ui/PageHeader';
import React, { useEffect, useState, useMemo, useRef } from 'react';
import { useCommunityStore } from '../../store/useCommunityStore';
import { useAuthStore } from '../../store/useAuthStore';
import { useToastStore } from '../../store/useToastStore';
import CommunityCard from '../../components/community/CommunityCard.tsx';
import { CommunityGridSkeleton } from '../../components/common/LoadingSkeletons';
import { motion, useReducedMotion } from 'framer-motion';
import { useSettingsStore } from '../../store/useSettingsStore';
import Input from '../../components/ui/Input';
import Button from '../../components/ui/Button';
import { Search, SlidersHorizontal, RotateCcw, Sparkles, Compass } from 'lucide-react';
import { categoryService } from '../../services';
import { useNavigate, useParams } from 'react-router-dom';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '../../components/ui/select';
import { communityCategoryPresentation } from '../../utils/communityCategoryPresentation';

export const ExplorePage: React.FC = () => {
  const { slug } = useParams<{ slug: string }>();
  const navigate = useNavigate();
  const { communities, hydrate, hydrateByCategory, hydrateSearch, hydrateMine } = useCommunityStore();
  const isAuthenticated = useAuthStore((state) => state.isAuthenticated);
  const reduced = useReducedMotion();
  const animationIntensity = useSettingsStore((state) => state.settings.animationIntensity);
  const quiet = reduced || animationIntensity !== 'full';
  const { addToast } = useToastStore();
  const [isLoadingCommunities, setIsLoadingCommunities] = useState(true);
  const [hasLoadedOnce, setHasLoadedOnce] = useState(false);
  const [loadFailed, setLoadFailed] = useState(false);
  const [retryCount, setRetryCount] = useState(0);

  const [searchQuery, setSearchQuery] = useState('');
  const [debouncedSearch, setDebouncedSearch] = useState('');
  const [categories, setCategories] = useState<Array<{ id: number; name: string; slug: string }>>([]);
  const [sortBy, setSortBy] = useState<'all' | 'members' | 'newest' | 'alphabetical'>('all');
  const [visibleCounts, setVisibleCounts] = useState<Record<string, number>>({});
  const [initiallyJoinedIds, setInitiallyJoinedIds] = useState<Set<string> | null>(null);
  const membershipSnapshotAuth = useRef<boolean | null>(null);

  useEffect(() => {
    categoryService.list().then(setCategories).catch(() => setCategories([]));
  }, []);

  useEffect(() => {
    const timeoutId = window.setTimeout(() => setDebouncedSearch(searchQuery.trim()), 300);
    return () => window.clearTimeout(timeoutId);
  }, [searchQuery]);

  useEffect(() => {
    let active = true;
    setIsLoadingCommunities(true);
    setLoadFailed(false);
    const load = async () => {
      if (membershipSnapshotAuth.current !== isAuthenticated) {
        membershipSnapshotAuth.current = isAuthenticated;
        setInitiallyJoinedIds(null);
        if (isAuthenticated) {
          try { await hydrateMine(); } catch { /* Keep discovery usable if the personal list is unavailable. */ }
        }
        const joinedIds = isAuthenticated
          ? useCommunityStore.getState().myCommunities.map((community) => community.id)
          : [];
        if (active) setInitiallyJoinedIds(new Set(joinedIds));
      }

      const loadCommunities = debouncedSearch && !slug
        ? hydrateSearch(debouncedSearch)
        : slug
          ? hydrateByCategory(slug)
          : hydrate();
      await loadCommunities;
    };
    load()
      .catch((error: unknown) => {
        if (active) {
          setLoadFailed(true);
          addToast(error instanceof Error ? error.message : 'Không thể tải danh sách cộng đồng.', 'error');
        }
      })
      .finally(() => {
        if (active) {
          setIsLoadingCommunities(false);
          setHasLoadedOnce(true);
        }
      });
    return () => { active = false; };
  }, [addToast, debouncedSearch, hydrate, hydrateByCategory, hydrateMine, hydrateSearch, isAuthenticated, retryCount, slug]);

  const selectedCategory = slug || '';

  const filteredCommunities = useMemo(() => {
    const matchingCommunities = communities
      .filter((c) => {
        // Private communities belong in a user's own community list, not public discovery.
        if (c.visibility === 'PRIVATE') return false;

        const matchesQuery =
          (c.displayName || c.name).toLowerCase().includes(searchQuery.toLowerCase()) ||
          c.name.toLowerCase().includes(searchQuery.toLowerCase()) ||
          (c.description || '').toLowerCase().includes(searchQuery.toLowerCase());

        const selectedCategoryName = categories.find((item) => item.slug === selectedCategory)?.name;
        const matchesCategory = !selectedCategory || c.category === selectedCategoryName;

        return matchesQuery && matchesCategory;
      });
    if (sortBy === 'all') return matchingCommunities;
    return matchingCommunities.sort((a, b) => {
      if (sortBy === 'members') return b.memberCount - a.memberCount;
      if (sortBy === 'newest') return new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime();
      return (a.displayName || a.name).localeCompare(b.displayName || b.name);
    });
  }, [communities, categories, searchQuery, selectedCategory, sortBy]);

  const discoveryCommunities = useMemo(
    () => filteredCommunities.filter((community) => !initiallyJoinedIds?.has(community.id)),
    [filteredCommunities, initiallyJoinedIds]
  );
  const isAllView = !selectedCategory && !searchQuery.trim();
  const recommendedCommunities = useMemo(
    () => [...discoveryCommunities].sort((a, b) => b.memberCount - a.memberCount),
    [discoveryCommunities]
  );
  const categoryGroups = useMemo(() => categories
    .map((category) => ({
      ...category,
      communities: discoveryCommunities.filter((community) => community.category === category.name),
    }))
    .filter((category) => category.communities.length > 0), [categories, discoveryCommunities]);

  useEffect(() => {
    setVisibleCounts({});
  }, [selectedCategory, debouncedSearch, sortBy]);

  const renderCommunityGroup = (key: string, items: typeof discoveryCommunities) => {
    const visibleCount = visibleCounts[key] ?? 6;
    const visibleItems = items.slice(0, visibleCount);
    const remainingCount = Math.max(0, items.length - visibleItems.length);
    return <>
      <div className="community-directory">
        {visibleItems.map((community) => <CommunityCard key={community.id} community={community} />)}
      </div>
      {remainingCount > 0 && (
        <div className="directory-show-more-wrap">
          <Button variant="secondary" size="sm" className="directory-show-more" onClick={() => setVisibleCounts((counts) => ({ ...counts, [key]: visibleCount + 6 }))}>
            Xem thêm
          </Button>
        </div>
      )}
    </>;
  };

  const handleResetFilters = () => {
    setSearchQuery('');
    navigate('/explore', { preventScrollReset: true });
    setSortBy('all');
  };

  return (
    <div className="explore-page text-left">
      <PageHeader icon={<Compass size={18} />} title="Khám phá cộng đồng" description="Tìm những người cùng sở thích, bắt đầu một cuộc trò chuyện mới." />

      {/* FILTER BAR & SEARCH */}
      <div className="directory-filters">
        <div className="directory-search-row">
          {/* Search Box */}
          <div className="flex-1 w-full">
            <Input
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              onClear={() => setSearchQuery('')}
              showClear
              aria-label="Tìm cộng đồng"
              leftIcon={<Search className="w-4 h-4" />}
              placeholder="Tìm kiếm theo tên cộng đồng, từ khóa mô tả..."
              className="directory-search-input"
            />
          </div>

          {/* Sort Dropdown */}
          <div className="directory-sort-control">
            <SlidersHorizontal className="directory-sort-icon" aria-hidden="true" />
            <Select value={sortBy} onValueChange={(value) => {
              if (value === 'all' || value === 'members' || value === 'newest' || value === 'alphabetical') setSortBy(value);
            }}>
              <SelectTrigger aria-label="Sắp xếp cộng đồng" className="directory-sort-trigger">
                <SelectValue>
                  {sortBy === 'all' ? 'Tất cả'
                    : sortBy === 'members' ? 'Nhiều thành viên nhất'
                      : sortBy === 'newest' ? 'Mới tạo gần đây'
                        : 'Tên A–Z'}
                </SelectValue>
              </SelectTrigger>
              <SelectContent className="directory-sort-content">
                <SelectItem value="all" className="directory-sort-item">Tất cả</SelectItem>
                <SelectItem value="members" className="directory-sort-item">Nhiều thành viên nhất</SelectItem>
                <SelectItem value="newest" className="directory-sort-item">Mới tạo gần đây</SelectItem>
                <SelectItem value="alphabetical" className="directory-sort-item">Tên A–Z</SelectItem>
              </SelectContent>
            </Select>
          </div>
        </div>

        {/* Category Filter Chips */}
        <div className="directory-categories" role="group" aria-label="Danh mục cộng đồng">
          {[{ id: 0, name: 'Tất cả', slug: '' }, ...categories].map((cat) => {
            const presentation = communityCategoryPresentation(cat.name);
            const CategoryIcon = presentation.icon;
            const isSelected = selectedCategory === cat.slug;
            return <button
                key={cat.id}
                type="button"
                aria-pressed={isSelected}
                onClick={() => navigate(cat.slug ? `/explore/${encodeURIComponent(cat.slug)}` : '/explore', { preventScrollReset: true })}
                className={`directory-category-filter directory-category-filter--${presentation.tone} ${isSelected ? 'is-selected' : ''}`}
              >
                {isSelected && !quiet && (
                  <motion.span
                    layoutId="explore-category-pill"
                    aria-hidden="true"
                    className="explore-category-pill"
                    transition={{ duration: 0.22, ease: [0.22, 1, 0.36, 1] }}
                  />
                )}
                {cat.slug && <CategoryIcon size={14} aria-hidden="true" className="relative z-[1]" />}
                <span className="relative z-[1]">{cat.name}</span>
              </button>;
          })}
        </div>
      </div>

      {/* COMMUNITY GRID */}
      <section className="directory-results" aria-label="Danh sách cộng đồng" aria-busy={isLoadingCommunities}>
        <div className="directory-results-heading">
          <div aria-live="polite" className="text-sm font-medium text-[var(--text-secondary)]">
            {isLoadingCommunities ? 'Đang tải danh sách cộng đồng…' : <><span className="text-[var(--text-primary)]">{discoveryCommunities.length}</span> cộng đồng</>}
          </div>
          {(selectedCategory !== '' || searchQuery || sortBy !== 'all') && (
            <button
              onClick={handleResetFilters}
              className="flex items-center gap-1.5 text-sm text-[var(--color-orange-ink)] hover:underline cursor-pointer focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[var(--focus-ring)] rounded"
            >
              <RotateCcw className="w-3.5 h-3.5" />
              <span>Đặt lại bộ lọc</span>
            </button>
          )}
        </div>

        {isLoadingCommunities && !hasLoadedOnce ? (
          <CommunityGridSkeleton count={6} />
        ) : loadFailed ? (
          <div role="alert" className="community-empty">
            <h2 className="text-base font-semibold text-[var(--text-primary)]">Không tải được danh sách cộng đồng</h2>
            <p className="text-sm text-[var(--text-secondary)]">Kiểm tra kết nối rồi thử lại.</p>
            <Button variant="secondary" size="sm" onClick={() => setRetryCount((count) => count + 1)}>Thử lại</Button>
          </div>
        ) : discoveryCommunities.length > 0 ? (
          <div key={selectedCategory || 'all'} className={`directory-groups discuss-tab-panel transition-opacity duration-150 ${isLoadingCommunities ? 'opacity-65' : 'opacity-100'}`}>
            {isAllView ? (
              <>
                <section className="directory-group" aria-labelledby="recommended-communities-title">
                      <div className="directory-group-heading">
                    <div className="directory-group-title">
                      <span className="directory-group-icon directory-group-icon--recommended"><Sparkles size={17} aria-hidden="true" /></span>
                      <div>
                        <h2 id="recommended-communities-title">Đề xuất cho bạn</h2>
                        <p>Các cộng đồng được nhiều người quan tâm.</p>
                      </div>
                    </div>
                  </div>
                {renderCommunityGroup('recommended', recommendedCommunities)}
                </section>
                {categoryGroups.map((category) => {
                  const presentation = communityCategoryPresentation(category.name);
                  const CategoryIcon = presentation.icon;
                  return <section className="directory-group" key={category.id} aria-labelledby={`category-${category.id}-title`}>
                    <div className="directory-group-heading">
                      <div className="directory-group-title"><span className={`directory-group-icon directory-group-icon--category-${presentation.tone}`}><CategoryIcon size={17} aria-hidden="true" /></span><div><h2 id={`category-${category.id}-title`}>{category.name}</h2></div></div>
                      <span className="directory-group-count">{category.communities.length}</span>
                    </div>
                    {renderCommunityGroup(`category-${category.id}`, category.communities)}
                  </section>;
                })}
              </>
            ) : (
              <section className="directory-group" aria-labelledby="other-communities-title">
                <div className="directory-group-heading">
                  <div className="directory-group-title">
                    <span className="directory-group-icon directory-group-icon--category"><Compass size={17} aria-hidden="true" /></span>
                    <div>
                      <h2 id="other-communities-title">Khám phá cộng đồng khác</h2>
                      <p>Tìm thêm nơi phù hợp và tham gia cuộc trò chuyện.</p>
                    </div>
                  </div>
                  <span className="directory-group-count">{discoveryCommunities.length}</span>
                </div>
                {renderCommunityGroup('filtered', discoveryCommunities)}
              </section>
            )}
          </div>
        ) : isLoadingCommunities ? (
          <CommunityGridSkeleton count={3} />
        ) : (
          <div className="community-empty">
            <Search size={24} aria-hidden="true" />
            <h2 className="text-base font-semibold text-[var(--text-primary)]">Không tìm thấy cộng đồng nào</h2>
            <p className="text-sm text-[var(--text-secondary)]">
              {searchQuery.trim()
                ? `Không có cộng đồng nào khớp với “${searchQuery.trim()}”. Hãy thử từ khóa khác.`
                : 'Thử chọn danh mục khác hoặc điều chỉnh cách sắp xếp.'}
            </p>
            <Button variant="secondary" size="sm" onClick={handleResetFilters}>
              Đặt lại toàn bộ bộ lọc
            </Button>
          </div>
        )}
      </section>
    </div>
  );
};

export default ExplorePage;
