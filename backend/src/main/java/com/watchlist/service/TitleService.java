package com.watchlist.service;

import com.watchlist.entity.ListEntry;
import com.watchlist.entity.Title;
import com.watchlist.entity.Watchlist;
import com.watchlist.repository.ListEntryRepository;
import com.watchlist.repository.TitleRepository;
import com.watchlist.repository.TitleSpecifications;
import com.watchlist.repository.WatchlistRepository;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class TitleService {
    private final TitleRepository repository;
    private final ListEntryRepository listEntryRepository;
    private final WatchlistRepository watchlistRepository;

    public TitleService(TitleRepository repository, ListEntryRepository listEntryRepository, WatchlistRepository watchlistRepository){
        this.repository = repository;
        this.listEntryRepository = listEntryRepository;
        this.watchlistRepository = watchlistRepository;
    }

    public Title getTitleById(Long titleId){
        return repository.findById(titleId).orElseThrow();
    }

    public Title getRandomTitle(Long watchlistId){
        List<ListEntry> entries = listEntryRepository.findByWatchlist_IdAndTitle_WatchedFalse(watchlistId);
        if (entries.isEmpty()) {
            throw new IllegalStateException("No unwatched titles in this watchlist");
        }
        int index = ThreadLocalRandom.current().nextInt(entries.size());
        return entries.get(index).getTitle();
    }

    public Title getRandomTitle(String category){
        List<Title> titles = (category == null || category.isBlank())
                ? repository.findByWatchedFalse()
                : repository.findByCategoryAndWatchedFalse(category);
        if (titles.isEmpty()) {
            throw new IllegalStateException("No unwatched titles available");
        }
        int index = ThreadLocalRandom.current().nextInt(titles.size());
        return titles.get(index);
    }

    public void deleteTitleById(Long titleId){
        repository.deleteById(titleId);
    }

    public List<Title> getAllTitles(){
        return repository.findAll();
    }

    public List<Title> getAllTitlesByCategory(String category){
        return repository.findByCategory(category);
    }

    public List<Title> searchTitles(String category, Boolean watched, String search,
                                      Integer lengthMin, Integer lengthMax, Long listId, String sortBy){
        Specification<Title> spec = Specification.where(TitleSpecifications.category(category))
                .and(TitleSpecifications.watched(watched))
                .and(TitleSpecifications.nameContains(search))
                .and(TitleSpecifications.lengthBetween(lengthMin, lengthMax))
                .and(TitleSpecifications.inList(listId));

        List<Title> results = repository.findAll(spec);

        if ("provider".equalsIgnoreCase(sortBy)) {
            results.sort(Comparator.comparing(Title::getProvider, Comparator.nullsLast(String::compareToIgnoreCase)));
        } else if ("length".equalsIgnoreCase(sortBy)) {
            results.sort(Comparator.comparing(Title::getLengthMinutes, Comparator.nullsLast(Integer::compareTo)));
        }
        return results;
    }

    public Title createTitle(Title title){
        return repository.findByNameIgnoreCaseAndCategory(title.getName(), title.getCategory())
                .orElseGet(() -> repository.save(title));
    }

    public Title addTitleToWatchlists(Title title, List<Long> watchlistIds){
        Title savedTitle = createTitle(title);

        for (Long watchlistId : watchlistIds == null ? List.<Long>of() : watchlistIds) {
            boolean alreadyLinked = listEntryRepository
                    .findByWatchlist_IdAndTitle_Id(watchlistId, savedTitle.getId())
                    .isPresent();

            if (!alreadyLinked) {
                Watchlist watchlist = watchlistRepository.findById(watchlistId).orElseThrow();
                ListEntry entry = new ListEntry();
                entry.setWatchlist(watchlist);
                entry.setTitle(savedTitle);
                listEntryRepository.save(entry);
            }
        }

        return savedTitle;
    }

    public Title editTitle(Long titleId, Title newData){
        Title oldTitle = repository.findById(titleId).orElseThrow();

        var collision = repository.findByNameIgnoreCaseAndCategory(newData.getName(), newData.getCategory());
        if (collision.isPresent() && !collision.get().getId().equals(oldTitle.getId())) {
            Title target = collision.get();
            moveListMemberships(oldTitle, target);
            repository.delete(oldTitle);
            return target;
        }

        oldTitle.setName(newData.getName());
        oldTitle.setCategory(newData.getCategory());
        oldTitle.setLengthMinutes(newData.getLengthMinutes());
        oldTitle.setSeasons(newData.getSeasons());
        oldTitle.setProvider(newData.getProvider());
        return repository.save(oldTitle);
    }

    public Title setWatched(Long titleId, boolean watched){
        Title title = repository.findById(titleId).orElseThrow();
        title.setWatched(watched);
        return repository.save(title);
    }

    public void removeTitleFromWatchlist(Long watchlistId, Long titleId){
        listEntryRepository.findByWatchlist_IdAndTitle_Id(watchlistId, titleId)
                .ifPresent(listEntryRepository::delete);

        if (listEntryRepository.countByTitle_Id(titleId) == 0) {
            repository.deleteById(titleId);
        }
    }

    private void moveListMemberships(Title from, Title to){
        List<ListEntry> entries = listEntryRepository.findByTitle_Id(from.getId());
        for (ListEntry entry : entries) {
            boolean alreadyLinked = listEntryRepository
                    .findByWatchlist_IdAndTitle_Id(entry.getWatchlist().getId(), to.getId())
                    .isPresent();
            listEntryRepository.delete(entry);
            if (!alreadyLinked) {
                ListEntry newEntry = new ListEntry();
                newEntry.setWatchlist(entry.getWatchlist());
                newEntry.setTitle(to);
                listEntryRepository.save(newEntry);
            }
        }
    }
}
