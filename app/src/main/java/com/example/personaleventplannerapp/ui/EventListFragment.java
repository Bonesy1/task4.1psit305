package com.example.personaleventplannerapp.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.personaleventplannerapp.R;
import com.example.personaleventplannerapp.databinding.FragmentEventListBinding;

public class EventListFragment extends Fragment {

    private FragmentEventListBinding binding;
    private EventViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentEventListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(EventViewModel.class);

        EventAdapter adapter = new EventAdapter(event -> {
            Bundle args = new Bundle();
            args.putInt("eventId", event.getId());
            args.putString("title", "Edit Event");
            Navigation.findNavController(view).navigate(R.id.action_eventListFragment_to_addEditEventFragment, args);
        });

        binding.recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerView.setAdapter(adapter);

        viewModel.getAllEvents().observe(getViewLifecycleOwner(), adapter::submitList);

        binding.fabAddEvent.setOnClickListener(v -> {
            Navigation.findNavController(v).navigate(R.id.action_eventListFragment_to_addEditEventFragment);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
