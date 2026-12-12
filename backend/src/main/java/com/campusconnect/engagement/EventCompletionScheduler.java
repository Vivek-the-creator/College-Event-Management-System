package com.campusconnect.engagement;

import com.campusconnect.entity.EventProposalEntity;
import com.campusconnect.entity.EventProposalEntity.EventStatus;
import com.campusconnect.entity.NotificationEntity;
import com.campusconnect.repository.EventProposalRepository;
import com.campusconnect.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Component
public class EventCompletionScheduler {

    private static final Logger log = LoggerFactory.getLogger(EventCompletionScheduler.class);

    private final EventProposalRepository proposalRepository;
    private final NotificationRepository notificationRepository;
    private final EngagementService engagementService;

    public EventCompletionScheduler(
            EventProposalRepository proposalRepository,
            NotificationRepository notificationRepository,
            EngagementService engagementService) {
        this.proposalRepository = proposalRepository;
        this.notificationRepository = notificationRepository;
        this.engagementService = engagementService;
    }

    /**
     * Runs every 15 minutes to mark past ACCEPTED events as COMPLETED,
     * award completion points to the proposer, and notify the author/mentor.
     */
    @Scheduled(fixedDelay = 900_000)
    @Transactional
    public void completeFinishedEvents() {
        Instant now = Instant.now();
        List<EventProposalEntity> finished = proposalRepository.findByStatusAndEndDateBefore(EventStatus.ACCEPTED, now);

        for (EventProposalEntity event : finished) {
            event.setStatus(EventStatus.COMPLETED);
            event.setCompletedAt(now);
            event.setUpdatedAt(now);
            proposalRepository.save(event);

            engagementService.awardPoints(event.getAuthorId(), 30, "Event completed: " + event.getTitle(), event.getId());

            if (event.getMentorFacultyId() != null) {
                NotificationEntity mentorNote = new NotificationEntity();
                mentorNote.setUserId(event.getMentorFacultyId());
                mentorNote.setTitle("Event Completed");
                mentorNote.setMessage("Mentored event \"" + event.getTitle() + "\" has ended and is ready for rating.");
                mentorNote.setProposalId(event.getId());
                notificationRepository.save(mentorNote);
            }
        }

        if (!finished.isEmpty()) {
            log.info("Auto-completed {} finished event(s)", finished.size());
        }
    }
}
