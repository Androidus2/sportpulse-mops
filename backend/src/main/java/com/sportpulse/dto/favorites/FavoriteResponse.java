package com.sportpulse.dto.favorites;

import com.sportpulse.model.Favorite;

public record FavoriteResponse(String type, String sport, long id, String name, String logo) {

	public static FavoriteResponse of(Favorite favorite) {
		return new FavoriteResponse(favorite.type(), favorite.sport(), favorite.itemId(), favorite.name(),
				favorite.logo());
	}
}
