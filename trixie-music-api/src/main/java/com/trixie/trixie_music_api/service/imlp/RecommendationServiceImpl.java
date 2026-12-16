package com.trixie.trixie_music_api.service.imlp;

import com.trixie.trixie_music_api.dto.response.*;
import com.trixie.trixie_music_api.model.*;
import com.trixie.trixie_music_api.repository.*;
import com.trixie.trixie_music_api.service.RecommendationService;
import com.trixie.trixie_music_api.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecommendationServiceImpl implements RecommendationService {

    private final SongRepository songRepository;
    private final AlbumRepository albumRepository;
    private final ArtistRepository artistRepository;
    private final SecurityUtil securityUtil;

    @Override
    @Transactional(readOnly = true)
    public HomeRecommendationsResponse getHomeRecommendations() {
        Optional<User> currentUserOpt = securityUtil.getAuthenticatedUserOptional();

        Set<UUID> likedSongIds = Set.of();
        Set<UUID> favoriteArtistIds = Set.of();
        Set<UUID> favoriteAlbumIds = Set.of();
        Set<UUID> likedArtistIds = new HashSet<>();
        Set<UUID> likedCategoryIds = new HashSet<>();

        if (currentUserOpt.isPresent()) {
            User user = currentUserOpt.get();
            likedSongIds = songRepository.findLikedSongIdsByUserId(user.getId());
            favoriteArtistIds = user.getFavoriteArtists().stream().map(Artist::getId).collect(Collectors.toSet());
            favoriteAlbumIds = user.getFavouriteAlbums().stream().map(Album::getId).collect(Collectors.toSet());

            likedArtistIds.addAll(songRepository.findLikedArtistIdsByUserId(user.getId()));
            likedArtistIds.addAll(favoriteArtistIds);
            likedCategoryIds.addAll(songRepository.findLikedCategoryIdsByUserId(user.getId()));
        }

        boolean hasPreferences = !likedArtistIds.isEmpty() || !likedCategoryIds.isEmpty();

        Set<UUID> finalFavArtists = favoriteArtistIds;
        List<ArtistCardResponse> artists = artistRepository.findTopGlobalArtists(PageRequest.of(0, 4)).stream()
                .map(a -> ArtistCardResponse.builder()
                        .id(a.getId())
                        .name(a.getName())
                        .imageRoute(a.getPfpRoute())
                        .isFavorite(finalFavArtists.contains(a.getId()))
                        .build())
                .toList();

        List<Album> albumEntities = hasPreferences
                ? albumRepository.findRecommendedAlbums(
                        likedArtistIds.isEmpty() ? Set.of(UUID.randomUUID()) : likedArtistIds,
                        likedCategoryIds.isEmpty() ? Set.of(UUID.randomUUID()) : likedCategoryIds,
                        PageRequest.of(0, 5))
                : List.of();

        if (albumEntities.isEmpty()) {
            albumEntities = albumRepository.findTopGlobalAlbums(PageRequest.of(0, 5));
        }

        Set<UUID> finalFavAlbums = favoriteAlbumIds;
        List<AlbumCardResponse> albums = albumEntities.stream()
                .map(al -> AlbumCardResponse.builder()
                        .id(al.getId())
                        .name(al.getName())
                        .coverRoute(al.getCoverRoute())
                        .artistId(al.getArtist().getId())
                        .artistName(al.getArtist().getName())
                        .isFavorite(finalFavAlbums.contains(al.getId()))
                        .categories(al.getCategories().stream().map(Category::getName).toList())
                        .build())
                .toList();

        List<Song> songEntities = hasPreferences
                ? songRepository.findRecommendedSongs(
                        likedArtistIds.isEmpty() ? Set.of(UUID.randomUUID()) : likedArtistIds,
                        likedCategoryIds.isEmpty() ? Set.of(UUID.randomUUID()) : likedCategoryIds,
                        PageRequest.of(0, 10))
                : List.of();

        if (songEntities.isEmpty()) {
            songEntities = songRepository.findTopGlobalSongs(PageRequest.of(0, 10));
        }

        Set<UUID> finalLikedSongs = likedSongIds;
        List<SongCardResponse> songs = songEntities.stream()
                .map(s -> SongCardResponse.builder()
                        .id(s.getId())
                        .name(s.getName())
                        .coverRoute(resolveEffectiveCover(s))
                        .durationSeconds(s.getDurationInSeconds())
                        .playCount(s.getPlayCount())
                        .artistId(s.getArtist().getId())
                        .artistName(s.getArtist().getName())
                        .albumId(s.getAlbum() != null ? s.getAlbum().getId() : null)
                        .albumName(s.getAlbum() != null ? s.getAlbum().getName() : null)
                        .isLiked(finalLikedSongs.contains(s.getId()))
                        .categories(s.getCategories().stream().map(Category::getName).toList())
                        .build())
                .toList();

        return HomeRecommendationsResponse.builder()
                .personalized(hasPreferences && !songEntities.isEmpty())
                .featuredArtists(artists)
                .recommendedAlbums(albums)
                .recommendedSongs(songs)
                .build();
    }

    private String resolveEffectiveCover(Song song) {
        if (song.getCoverRoute() != null && !song.getCoverRoute().isBlank()) {
            return song.getCoverRoute();
        }
        return (song.getAlbum() != null) ? song.getAlbum().getCoverRoute() : null;
    }
}
