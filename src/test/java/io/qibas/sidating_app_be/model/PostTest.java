package io.qibas.sidating_app_be.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PostTest {

    private Post post;
    private UUID postId;
    private UUID userProfileId;

    @BeforeEach
    void setUp() {
        postId = UUID.randomUUID();
        userProfileId = UUID.randomUUID();
        
        post = Post.builder()
                .id(postId)
                .userProfileId(userProfileId)
                .imageUrl("https://example.com/image.jpg")
                .caption("Test Caption")
                .isActive(true)
                .build();
    }

    @Test
    void testOnCreate() {
        // ✅ Test @PrePersist method onCreate()
        Post newPost = new Post();
        newPost.onCreate(); // Manually call to test

        assertNotNull(newPost.getCreatedAt());
        assertNotNull(newPost.getUpdatedAt());
        assertEquals(newPost.getCreatedAt(), newPost.getUpdatedAt());
        
        // Test that createdAt and updatedAt are set to current time (within 1 second)
        LocalDateTime now = LocalDateTime.now();
        assertTrue(newPost.getCreatedAt().isBefore(now.plusSeconds(1)));
        assertTrue(newPost.getCreatedAt().isAfter(now.minusSeconds(1)));
    }

    @Test
    void testOnUpdate() {
        // ✅ Test @PreUpdate method onUpdate()
        LocalDateTime originalCreatedAt = LocalDateTime.now().minusHours(1);
        LocalDateTime originalUpdatedAt = LocalDateTime.now().minusMinutes(30);
        
        post.setCreatedAt(originalCreatedAt);
        post.setUpdatedAt(originalUpdatedAt);
        
        // Simulate update
        post.onUpdate(); // Manually call to test
        
        // createdAt should remain unchanged
        assertEquals(originalCreatedAt, post.getCreatedAt());
        
        // updatedAt should be updated to current time
        assertNotEquals(originalUpdatedAt, post.getUpdatedAt());
        assertTrue(post.getUpdatedAt().isAfter(originalUpdatedAt));
        
        // updatedAt should be close to current time (within 1 second)
        LocalDateTime now = LocalDateTime.now();
        assertTrue(post.getUpdatedAt().isBefore(now.plusSeconds(1)));
        assertTrue(post.getUpdatedAt().isAfter(now.minusSeconds(1)));
    }

    @Test
    void testIsDeletedWhenNull() {
        // ✅ Test isDeleted() when deletedAt is null
        post.setDeletedAt(null);
        
        assertFalse(post.isDeleted());
    }

    @Test
    void testIsDeletedWhenNotNull() {
        // ✅ Test isDeleted() when deletedAt is set
        LocalDateTime deletedTime = LocalDateTime.now();
        post.setDeletedAt(deletedTime);
        
        assertTrue(post.isDeleted());
    }

    @Test
    void testPostBuilderAndGetters() {
        // ✅ Test builder pattern and getters untuk coverage lengkap
        LocalDateTime createdAt = LocalDateTime.now();
        LocalDateTime updatedAt = LocalDateTime.now();
        LocalDateTime deletedAt = LocalDateTime.now();
        
        Post testPost = Post.builder()
                .id(postId)
                .userProfileId(userProfileId)
                .imageUrl("https://example.com/test.jpg")
                .caption("Test Caption")
                .isActive(true)
                .createdAt(createdAt)
                .updatedAt(updatedAt)
                .deletedAt(deletedAt)
                .build();

        assertEquals(postId, testPost.getId());
        assertEquals(userProfileId, testPost.getUserProfileId());
        assertEquals("https://example.com/test.jpg", testPost.getImageUrl());
        assertEquals("Test Caption", testPost.getCaption());
        assertTrue(testPost.getIsActive()); // ✅ isActive() bukan getIsActive()
        assertEquals(createdAt, testPost.getCreatedAt());
        assertEquals(updatedAt, testPost.getUpdatedAt());
        assertEquals(deletedAt, testPost.getDeletedAt());
    }

    @Test
    void testPostSetters() {
        // ✅ Test setters untuk coverage lengkap
        UUID newPostId = UUID.randomUUID();
        UUID newUserProfileId = UUID.randomUUID();
        LocalDateTime newCreatedAt = LocalDateTime.now();
        LocalDateTime newUpdatedAt = LocalDateTime.now();
        LocalDateTime newDeletedAt = LocalDateTime.now();

        post.setId(newPostId);
        post.setUserProfileId(newUserProfileId);
        post.setImageUrl("https://example.com/new-image.jpg");
        post.setCaption("New Caption");
        post.setIsActive(false); // ✅ setIsActive() bukan setActive()
        post.setCreatedAt(newCreatedAt);
        post.setUpdatedAt(newUpdatedAt);
        post.setDeletedAt(newDeletedAt);

        assertEquals(newPostId, post.getId());
        assertEquals(newUserProfileId, post.getUserProfileId());
        assertEquals("https://example.com/new-image.jpg", post.getImageUrl());
        assertEquals("New Caption", post.getCaption());
        assertFalse(post.getIsActive()); // ✅ isActive() bukan getIsActive()
        assertEquals(newCreatedAt, post.getCreatedAt());
        assertEquals(newUpdatedAt, post.getUpdatedAt());
        assertEquals(newDeletedAt, post.getDeletedAt());
    }

    @Test
    void testPostNoArgsConstructor() {
        // ✅ Test no-args constructor
        Post emptyPost = new Post();
        
        assertNull(emptyPost.getId());
        assertNull(emptyPost.getUserProfileId());
        assertNull(emptyPost.getImageUrl());
        assertNull(emptyPost.getCaption());
        // ✅ Untuk primitive boolean, default value adalah false, bukan null
        assertFalse(emptyPost.getIsActive()); // Default boolean value is false
        assertNull(emptyPost.getCreatedAt());
        assertNull(emptyPost.getUpdatedAt());
        assertNull(emptyPost.getDeletedAt());
    }

    // @Test
    // void testPostAllArgsConstructor() {
    //     // ✅ Test all-args constructor
    //     LocalDateTime createdAt = LocalDateTime.now();
    //     LocalDateTime updatedAt = LocalDateTime.now();
    //     LocalDateTime deletedAt = LocalDateTime.now();
        
    //     Post allArgsPost = new Post(
    //             postId, 
    //             userProfileId, 
    //             null, // userProfile object
    //             "https://example.com/all-args.jpg",
    //             "All Args Caption",
    //             null, // likes
    //             true,
    //             createdAt,
    //             updatedAt,
    //             deletedAt
    //     );

    //     assertEquals(postId, allArgsPost.getId());
    //     assertEquals(userProfileId, allArgsPost.getUserProfileId());
    //     assertEquals("https://example.com/all-args.jpg", allArgsPost.getImageUrl());
    //     assertEquals("All Args Caption", allArgsPost.getCaption());
    //     assertTrue(allArgsPost.isActive()); // ✅ isActive() bukan getIsActive()
    //     assertEquals(createdAt, allArgsPost.getCreatedAt());
    //     assertEquals(updatedAt, allArgsPost.getUpdatedAt());
    //     assertEquals(deletedAt, allArgsPost.getDeletedAt());
    // }

    @Test
    void testPostEqualsAndHashCode() {
        // ✅ Test equals dan hashCode (Lombok generated)
        Post post1 = Post.builder()
                .id(postId)
                .userProfileId(userProfileId)
                .imageUrl("https://example.com/image.jpg")
                .caption("Test Caption")
                .isActive(true)
                .build();

        Post post2 = Post.builder()
                .id(postId)
                .userProfileId(userProfileId)
                .imageUrl("https://example.com/image.jpg")
                .caption("Test Caption")
                .isActive(true)
                .build();

        assertEquals(post1, post2);
        assertEquals(post1.hashCode(), post2.hashCode());
    }

    @Test
    void testPostToString() {
        // ✅ Test toString method (Lombok generated)
        String postString = post.toString();
        
        assertNotNull(postString);
        assertTrue(postString.contains("Post"));
        assertTrue(postString.contains(postId.toString()));
        assertTrue(postString.contains("Test Caption"));
    }

    @Test
    void testLifecycleMethodsIntegration() {
        // ✅ Test integration of lifecycle methods
        Post newPost = new Post();
        
        // Test onCreate sets both timestamps
        newPost.onCreate();
        LocalDateTime originalCreated = newPost.getCreatedAt();
        LocalDateTime originalUpdated = newPost.getUpdatedAt();
        
        assertNotNull(originalCreated);
        assertNotNull(originalUpdated);
        assertEquals(originalCreated, originalUpdated);
        
        // Wait a bit and test onUpdate only changes updatedAt
        try {
            Thread.sleep(10); // Small delay to ensure different timestamps
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        newPost.onUpdate();
        
        assertEquals(originalCreated, newPost.getCreatedAt()); // Should not change
        assertNotEquals(originalUpdated, newPost.getUpdatedAt()); // Should change
        assertTrue(newPost.getUpdatedAt().isAfter(originalUpdated));
        
        // Test isDeleted after setting deletedAt
        assertFalse(newPost.isDeleted());
        newPost.setDeletedAt(LocalDateTime.now());
        assertTrue(newPost.isDeleted());
    }

    @Test
    void testIsActiveToggle() {
        // ✅ Test toggle isActive functionality
        assertTrue(post.getIsActive()); // Initially true from setUp()
        
        post.setIsActive(false);
        assertFalse(post.getIsActive());
        
        post.setIsActive(true);
        assertTrue(post.getIsActive());
    }

    @Test
    void testPostMutableFields() {
        // ✅ Test semua field yang bisa di-update
        String newImageUrl = "https://example.com/updated.jpg";
        String newCaption = "Updated Caption";
        
        post.setImageUrl(newImageUrl);
        post.setCaption(newCaption);
        post.setIsActive(false);
        
        assertEquals(newImageUrl, post.getImageUrl());
        assertEquals(newCaption, post.getCaption());
        assertFalse(post.getIsActive());
    }
}
