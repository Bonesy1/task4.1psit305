package com.example.personaleventplannerapp.data;

import android.app.Application;

import androidx.lifecycle.LiveData;

import java.util.List;

public class EventRepository {
    private EventDao eventDao;
    private LiveData<List<Event>> allEvents;

    public EventRepository(Application application) {
        EventDatabase db = EventDatabase.getDatabase(application);
        eventDao = db.eventDao();
        allEvents = eventDao.getAllEvents();
    }

    public LiveData<List<Event>> getAllEvents() {
        return allEvents;
    }

    public LiveData<Event> getEventById(int id) {
        return eventDao.getEventById(id);
    }

    public void insert(Event event) {
        EventDatabase.databaseWriteExecutor.execute(() -> eventDao.insert(event));
    }

    public void update(Event event) {
        EventDatabase.databaseWriteExecutor.execute(() -> eventDao.update(event));
    }

    public void delete(Event event) {
        EventDatabase.databaseWriteExecutor.execute(() -> eventDao.delete(event));
    }
}
