package se.yrgo.services.diary;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import se.yrgo.domain.Action;

@Service
@Transactional
public class DiaryManagementServiceMockImpl implements DiaryManagementService {

    private Set<Action> allActions = new HashSet<Action>();

    @Override
    public void recordAction(Action action) {
        // TODO Auto-generated method stub
    }

    @Override
    public List<Action> getAllIncompleteActions(String requiredUser) {
        // TODO Auto-generated method stub
        return null;
    }
}