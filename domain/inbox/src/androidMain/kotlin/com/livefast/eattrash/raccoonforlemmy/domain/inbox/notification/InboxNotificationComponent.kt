package com.livefast.eattrash.raccoonforlemmy.domain.inbox.notification

import com.livefast.eattrash.raccoonforlemmy.domain.inbox.coordinator.InboxCoordinator

interface InboxNotificationComponent {
    val inboxCoordinator: InboxCoordinator
}
