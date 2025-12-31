package com.sanatan.blog.config;

import com.sanatan.blog.model.Article;
import com.sanatan.blog.model.Comment;
import com.sanatan.blog.model.User;
import com.sanatan.blog.repository.ArticleRepository;
import com.sanatan.blog.repository.CommentRepository;
import com.sanatan.blog.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private ArticleRepository articleRepository;
    
    @Autowired
    private CommentRepository commentRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            seedUsers();
            seedArticles();
            seedComments();
        }
    }
    
    private void seedUsers() {
        // Admin user
        User admin = new User();
        admin.setUsername("admin");
        admin.setEmail("admin@example.com");
        admin.setPasswordHash(passwordEncoder.encode("AdminPass123!"));
        admin.setRoles(Arrays.asList("ADMIN", "USER"));
        admin.setCreatedAt(LocalDateTime.now());
        admin.setBanned(false);
        User.UserProfile adminProfile = new User.UserProfile();
        adminProfile.setDisplayName("Admin User");
        admin.setProfile(adminProfile);
        userRepository.save(admin);
        
        // Test users
        List<String[]> users = Arrays.asList(
            new String[]{"sheetanshu", "sheetanshu@gauritechtrade.com", "Password123!"},
            new String[]{"siddharth", "siddharth@gauritechtrade.com", "Password123!"},
            new String[]{"ayushmaan", "ayushmaan@gauritechtrade.com", "Password123!"}
        );
        
        for (String[] userData : users) {
            User user = new User();
            user.setUsername(userData[0]);
            user.setEmail(userData[1]);
            user.setPasswordHash(passwordEncoder.encode(userData[2]));
            user.setRoles(Arrays.asList("USER"));
            user.setCreatedAt(LocalDateTime.now());
            user.setBanned(false);
            User.UserProfile profile = new User.UserProfile();
            profile.setDisplayName(userData[0]);
            user.setProfile(profile);
            userRepository.save(user);
        }
    }
    
    private void seedArticles() {
        // Sanatan Dharma themed images
        // Using Pixabay and Unsplash for free Sanatan Dharma/Hinduism images
        String[] imageUrls = {
            "https://cdn.pixabay.com/photo/2016/11/29/09/16/architecture-1868667_1280.jpg", // Hindu temple architecture
            "https://cdn.pixabay.com/photo/2017/08/27/10/16/interior-2685521_1280.jpg", // Temple interior/spiritual
            "https://cdn.pixabay.com/photo/2016/11/29/05/45/astronomy-1867616_1280.jpg", // Puja rituals/offerings
            "https://cdn.pixabay.com/photo/2017/08/27/10/16/interior-2685521_1280.jpg", // Ancient scriptures
            "https://cdn.pixabay.com/photo/2016/11/29/09/16/architecture-1868667_1280.jpg"  // Sacred places
        };
        
        List<Object[]> articles = Arrays.asList(
            new Object[]{"dharma-basics", "Dharma: The Core Principles", 
                "<h2>Understanding Dharma</h2><p>Dharma is one of the fundamental concepts in Sanatan Dharma. It represents the cosmic order, moral duty, and righteous conduct that sustains the universe.</p><p>In essence, dharma guides individuals to live in harmony with nature, society, and the divine. It is not a rigid set of rules but a dynamic principle that adapts to time, place, and circumstances.</p>",
                Arrays.asList("dharma", "vedic", "philosophy"), imageUrls[0]},
            new Object[]{"vedas-and-upanishads", "Vedas & Upanishads: An Overview",
                "<h2>The Vedas</h2><p>The Vedas are the oldest sacred texts of Sanatan Dharma, composed in ancient Sanskrit. They are considered apauruṣeya, meaning 'not of human origin' - divinely revealed knowledge.</p><h2>The Upanishads</h2><p>The Upanishads, also known as Vedanta, are philosophical texts that explore the nature of reality, the self (Atman), and the ultimate reality (Brahman). They form the foundation of Hindu philosophy.</p>",
                Arrays.asList("vedas", "upanishads", "scriptures"), imageUrls[1]},
            new Object[]{"daily-puja-guide", "Daily Puja: Simple Guide for Beginners",
                "<h2>What is Puja?</h2><p>Puja is a form of worship in Sanatan Dharma that involves offering prayers, flowers, incense, and other items to deities. It is a way to express devotion and gratitude.</p><h2>Basic Steps</h2><ol><li>Clean the puja area</li><li>Place the deity image or idol</li><li>Light a lamp (diya)</li><li>Offer flowers and incense</li><li>Chant mantras or prayers</li><li>Perform aarti</li></ol>",
                Arrays.asList("puja", "worship", "rituals"), imageUrls[2]}
        );
        
        User admin = userRepository.findByEmail("admin@example.com").orElse(null);
        if (admin == null) return;
        
        int index = 0;
        for (Object[] articleData : articles) {
            Article article = new Article();
            article.setSlug((String) articleData[0]);
            article.setTitle((String) articleData[1]);
            article.setContent((String) articleData[2]);
            article.setTags((List<String>) articleData[3]);
            article.setAuthorId(admin.getId());
            article.setPublishedAt(LocalDateTime.now().minusDays(5));
            article.setStatus("PUBLISHED");
            Article.ArticleMeta meta = new Article.ArticleMeta();
            meta.setReadTimeMinutes(7);
            meta.setCoverImage((String) articleData[4]);
            article.setMeta(meta);
            article.setLikesCount(0);
            article.setViewsCount(0);
            articleRepository.save(article);
            index++;
        }
    }
    
    private void seedComments() {
        User sheetanshu = userRepository.findByEmail("sheetanshu@gauritechtrade.com").orElse(null);
        User siddharth = userRepository.findByEmail("siddharth@gauritechtrade.com").orElse(null);
        Article article = articleRepository.findBySlug("dharma-basics").orElse(null);
        
        if (sheetanshu == null || siddharth == null || article == null) return;
        
        Comment comment1 = new Comment();
        comment1.setArticleId(article.getId());
        comment1.setUserId(sheetanshu.getId());
        comment1.setParentId(null);
        comment1.setText("This article really helped me understand the concept of dharma. Thank you!");
        comment1.setCreatedAt(LocalDateTime.now().minusDays(2));
        comment1.setHidden(false);
        comment1 = commentRepository.save(comment1);
        
        Comment reply1 = new Comment();
        reply1.setArticleId(article.getId());
        reply1.setUserId(siddharth.getId());
        reply1.setParentId(comment1.getId());
        reply1.setText("I agree! The explanation is very clear.");
        reply1.setCreatedAt(LocalDateTime.now().minusDays(1));
        reply1.setHidden(false);
        commentRepository.save(reply1);
    }
}

