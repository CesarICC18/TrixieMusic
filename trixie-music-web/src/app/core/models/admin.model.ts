export interface GlobalTopSongItem {
  songId: string;
  name: string;
  artistName: string;
  coverRoute: string | null;
  playCount: number;
}

export interface CategoryDistributionItem {
  categoryId: string;
  categoryName: string;
  songCount: number;
  totalPlays: number;
}

export interface AdminDashboardStats {
  totalActiveUsers: number;
  totalActiveArtists: number;
  totalActiveAlbums: number;
  totalActiveSongs: number;
  catalogAudioSizeMb: number;
  diskTotalGb: number;
  diskUsedGb: number;
  diskFreeGb: number;
  top10Songs: GlobalTopSongItem[];
  categoryDistribution: CategoryDistributionItem[];
}

export interface ZeroPlaySong {
  songId: string;
  name: string;
  artistName: string;
  albumName: string | null;
  fileSizeMb: number;
  active: boolean;
}

export interface CategoryAdmin {
  id: string;
  name: string;
  active: boolean;
}

export interface UserAdminItem {
  id: string;
  username: string;
  email: string;
  pfpRoute: string | null;
  active: boolean;
  roles: string[];
}

export interface UserTopSongItem {
  songId: string;
  name: string;
  artistName: string;
  coverRoute: string | null;
  userPlayCount: number;
}

export interface UserTopCategoryItem {
  categoryId: string;
  categoryName: string;
  playCount: number;
}

export interface UserPersonalStats {
  totalPlays: number;
  totalCustomPlayLists: number;
  totalLikedSongs: number;
  top5Songs: UserTopSongItem[];
  top5Categories: UserTopCategoryItem[];
}

export interface AuditLogItem {
  id: string;
  username: string;
  date: string;
  action: 'CREATE' | 'UPDATE' | 'DELETE' | string;
  status: 'SUCCESS' | 'ERROR' | string;
  entityType: 'ARTIST' | 'ALBUM' | 'CATEGORY' | 'SONG' | 'USER' | string;
  entityId: string | null;
  detail: string;
}

export interface ArtistAdmin {
  id: string;
  name: string;
  imageRoute: string | null;
  active: boolean;
}

export interface CategorySelect {
  id: string;
  name: string;
}


export interface AlbumAdmin {
  id: string;
  name: string;
  coverRoute: string | null;
  active: boolean;
  categories: CategorySelect[];
}

export interface SongAdminItem {
  id: string;
  name: string;
  coverRoute: string | null;
  durationSeconds: number;
  fileSizeMb: number;
  playCount: number;
  active: boolean;
  categories: string[];
}

export interface SongAdminDetail {
  id: string;
  name: string;
  artistId: string;
  albumId: string | null;
  categoryIds: string[];
  coverRoute: string | null;
  durationSeconds: number;
  fileSizeMb: number;
  active: boolean;
}
