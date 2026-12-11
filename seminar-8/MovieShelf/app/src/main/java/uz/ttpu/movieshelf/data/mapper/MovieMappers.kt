package uz.ttpu.movieshelf.data.mapper

import uz.ttpu.movieshelf.data.remote.MovieDto
import uz.ttpu.movieshelf.domain.model.Movie

// Why is the mapper in the data layer and not in the domain?
// The domain is the inner layer and must not know about DTOs (they mirror the server's JSON,
// which is a data-layer detail). The data layer already knows both MovieDto and Movie, so the
// conversion happens at that boundary and a renamed JSON field never reaches the domain or UI.
fun MovieDto.toDomain(isFavorite: Boolean): Movie = Movie(
    id = id,
    title = title,
    year = releaseYear,
    rating = score,
    isFavorite = isFavorite,
)
