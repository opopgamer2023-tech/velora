package io.github.velora.library;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.random.RandomGenerator;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** The songs listed under library.tracks in config.yml. */
public final class MusicLibrary {

    private static final Pattern VALID_ID = Pattern.compile("[a-z0-9_-]{1,64}");
    private static final int LONGEST_TEXT = 60;

    private final List<Track> tracks;

    private MusicLibrary(List<Track> tracks) {
        this.tracks = tracks;
    }

    /** Reads the config entries. Bad entries are skipped and reported, never fatal. */
    public static MusicLibrary load(List<Map<?, ?>> entries, Consumer<String> warn) {
        Map<String, Track> byId = new LinkedHashMap<>();
        int number = 0;
        for (Map<?, ?> entry : entries) {
            number++;
            String id = text(entry, "id", "").toLowerCase(Locale.ROOT);
            String title = text(entry, "title", "");
            if (!VALID_ID.matcher(id).matches() || title.isEmpty()) {
                warn.accept("library.tracks entry " + number
                        + " was skipped: it needs a title and an id (a-z, 0-9, _ or -).");
                continue;
            }
            if (byId.containsKey(id)) {
                warn.accept("library.tracks entry " + number + " was skipped: the id " + id
                        + " is already used.");
                continue;
            }
            byId.put(id, new Track(id, title,
                    text(entry, "artist", "Unknown artist"),
                    text(entry, "licence", "Licence not stated")));
        }
        return new MusicLibrary(List.copyOf(byId.values()));
    }

    private static String text(Map<?, ?> entry, String key, String fallback) {
        Object value = entry.get(key);
        String text = value == null ? "" : value.toString().strip();
        if (text.isEmpty()) {
            return fallback;
        }
        return text.length() > LONGEST_TEXT ? text.substring(0, LONGEST_TEXT) : text;
    }

    public List<Track> all() {
        return tracks;
    }

    public Set<String> ids() {
        return tracks.stream().map(Track::id).collect(Collectors.toSet());
    }

    public Optional<Track> byId(String id) {
        return tracks.stream().filter(track -> track.id().equals(id)).findFirst();
    }

    /** Matches part of the title or artist, ignoring capital letters. */
    public List<Track> search(String query) {
        String wanted = query.strip().toLowerCase(Locale.ROOT);
        if (wanted.isEmpty()) {
            return List.of();
        }
        return tracks.stream()
                .filter(track -> track.title().toLowerCase(Locale.ROOT).contains(wanted)
                        || track.artist().toLowerCase(Locale.ROOT).contains(wanted))
                .toList();
    }

    /** A random song, avoiding the current one when there is another to choose. */
    public Optional<Track> random(RandomGenerator random, String currentId) {
        List<Track> choices = tracks.size() > 1
                ? tracks.stream().filter(track -> !track.id().equals(currentId)).toList()
                : tracks;
        return choices.isEmpty()
                ? Optional.empty()
                : Optional.of(choices.get(random.nextInt(choices.size())));
    }

    /** The song after the current one. Goes back to the start after the last song. */
    public Optional<Track> next(String currentId) {
        if (tracks.isEmpty()) {
            return Optional.empty();
        }
        for (int i = 0; i < tracks.size(); i++) {
            if (tracks.get(i).id().equals(currentId)) {
                return Optional.of(tracks.get((i + 1) % tracks.size()));
            }
        }
        return Optional.of(tracks.getFirst());
    }
}
