package com.example.personaleventplannerapp.ui;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.example.personaleventplannerapp.data.Event;
import com.example.personaleventplannerapp.databinding.FragmentAddEditEventBinding;
import com.google.android.material.snackbar.Snackbar;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class AddEditEventFragment extends Fragment {

    private FragmentAddEditEventBinding binding;
    private EventViewModel viewModel;
    private Calendar calendar = Calendar.getInstance();
    private int eventId = -1;
    private Event currentEvent;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAddEditEventBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(EventViewModel.class);

        if (getArguments() != null) {
            eventId = getArguments().getInt("eventId", -1);
        }

        if (eventId != -1) {
            binding.buttonDelete.setVisibility(View.VISIBLE);
            viewModel.getEventById(eventId).observe(getViewLifecycleOwner(), event -> {
                if (event != null) {
                    currentEvent = event;
                    binding.editTextTitle.setText(event.getTitle());
                    binding.editTextCategory.setText(event.getCategory());
                    binding.editTextLocation.setText(event.getLocation());
                    calendar.setTimeInMillis(event.getDateTime());
                    updateDateDisplay();
                    updateTimeDisplay();
                }
            });
        }

        binding.buttonPickDate.setOnClickListener(v -> showDatePicker());
        binding.buttonPickTime.setOnClickListener(v -> showTimePicker());
        binding.buttonSave.setOnClickListener(v -> saveEvent());
        binding.buttonDelete.setOnClickListener(v -> deleteEvent());
    }

    private void showDatePicker() {
        new DatePickerDialog(requireContext(), (view, year, month, dayOfMonth) -> {
            calendar.set(Calendar.YEAR, year);
            calendar.set(Calendar.MONTH, month);
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            updateDateDisplay();
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void showTimePicker() {
        new TimePickerDialog(requireContext(), (view, hourOfDay, minute) -> {
            calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
            calendar.set(Calendar.MINUTE, minute);
            updateTimeDisplay();
        }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true).show();
    }

    private void updateDateDisplay() {
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        binding.textViewDateDisplay.setText(sdf.format(calendar.getTime()));
    }

    private void updateTimeDisplay() {
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
        binding.textViewTimeDisplay.setText(sdf.format(calendar.getTime()));
    }

    private void saveEvent() {
        String title = binding.editTextTitle.getText().toString().trim();
        String category = binding.editTextCategory.getText().toString().trim();
        String location = binding.editTextLocation.getText().toString().trim();

        if (title.isEmpty()) {
            Snackbar.make(binding.getRoot(), "Title is required", Snackbar.LENGTH_SHORT).show();
            return;
        }

        if (calendar.getTimeInMillis() < System.currentTimeMillis() && eventId == -1) {
            Snackbar.make(binding.getRoot(), "Cannot pick a date in the past", Snackbar.LENGTH_SHORT).show();
            return;
        }

        if (eventId == -1) {
            Event event = new Event(title, category, location, calendar.getTimeInMillis());
            viewModel.insert(event);
            Toast.makeText(getContext(), "Event saved", Toast.LENGTH_SHORT).show();
        } else {
            currentEvent.setTitle(title);
            currentEvent.setCategory(category);
            currentEvent.setLocation(location);
            currentEvent.setDateTime(calendar.getTimeInMillis());
            viewModel.update(currentEvent);
            Toast.makeText(getContext(), "Event updated", Toast.LENGTH_SHORT).show();
        }

        Navigation.findNavController(requireView()).popBackStack();
    }

    private void deleteEvent() {
        if (currentEvent != null) {
            viewModel.delete(currentEvent);
            Toast.makeText(getContext(), "Event deleted", Toast.LENGTH_SHORT).show();
            Navigation.findNavController(requireView()).popBackStack();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
