export interface SongCard {
  id: string;
  name: string;
  coverRoute: string | null;
  durationSeconds: number;
  playCount: number;
  artistId: string;
  artistName: string;
  albumId: string | null;
  albumName: string | null;
  liked?: boolean;
  isLiked?: boolean;
  categories: string[];
}

export interface ArtistCard {
  id: string;
  name: string;
  imageRoute: string | null;
  favorite?: boolean;
  isFavorite?: boolean;
}

export interface AlbumCard {
  id: string;
  name: string;
  coverRoute: string | null;
  artistId: string;
  artistName: string;
  favorite?: boolean;
  isFavorite?: boolean;
  categories: string[];
}

export interface RecentlyPlayed {
  songId: string;
  name: string;
  coverRoute: string | null;
  durationSeconds: number;
  artistId: string;
  artistName: string;
  albumId: string | null;
  albumName: string | null;
  userPlayCount: number;
  lastPlayedAt: string;
  isLiked: boolean;
}

export interface HomeRecommendations {
  personalized: boolean;
  featuredArtists: ArtistCard[];
  recommendedAlbums: AlbumCard[];
  recommendedSongs: SongCard[];
}
