import { createContext, useCallback, useContext, useEffect, useRef, useState } from 'react';
import { loadFavourites, toggleFavourite } from './services/favouriteService';

const FavouritesContext = createContext(null);

/**
 * Shares the favourite ids with every screen, so starring an event on the details screen
 * also updates the Events and Favourites tabs.
 */
export function FavouritesProvider({ children }) {
  const [ids, setIds] = useState(new Set());
  // The latest ids, so two quick taps do not both start from the same old set.
  const latest = useRef(ids);

  useEffect(() => {
    loadFavourites().then((saved) => {
      latest.current = saved;
      setIds(saved);
    });
  }, []);

  const toggle = useCallback(async (eventId) => {
    const next = await toggleFavourite(latest.current, eventId);
    latest.current = next;
    setIds(next);
  }, []);

  const isFavourite = useCallback((eventId) => ids.has(eventId), [ids]);

  return (
    <FavouritesContext.Provider value={{ isFavourite, toggle }}>
      {children}
    </FavouritesContext.Provider>
  );
}

export function useFavourites() {
  return useContext(FavouritesContext);
}
