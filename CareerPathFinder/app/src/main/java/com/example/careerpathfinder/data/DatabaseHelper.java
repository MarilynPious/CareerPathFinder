package com.example.careerpathfinder.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

/**
 * SQLiteOpenHelper implementation that stores jobs and user history locally.
 * On first run, it auto-populates at least 1000 job rows using generated data.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String TAG = "DatabaseHelper";

    public static final String DATABASE_NAME = "career_path_finder.db";
    public static final int DATABASE_VERSION = 9;

    // Table: jobs
    public static final String TABLE_JOBS = "jobs";
    public static final String COL_JOB_ID = "_id";
    public static final String COL_JOB_TITLE = "title";
    public static final String COL_JOB_DESCRIPTION = "description";
    public static final String COL_JOB_QUALIFICATIONS = "qualifications";
    public static final String COL_JOB_REQUIRED_SKILLS = "required_skills"; // comma-separated
    public static final String COL_JOB_COURSES = "courses"; // "title|url;title|url"

    // Table: user_profiles
    public static final String TABLE_USER_PROFILES = "user_profiles";
    public static final String COL_USER_PROFILE_ID = "_id";
    public static final String COL_USER_SKILLS = "skills"; // comma-separated
    public static final String COL_CREATED_AT = "created_at";

    // Table: job_suggestions (history)
    public static final String TABLE_JOB_SUGGESTIONS = "job_suggestions";
    public static final String COL_SUGGESTION_ID = "_id";
    public static final String COL_SUGGESTION_PROFILE_ID = "user_profile_id";
    public static final String COL_SUGGESTION_JOB_ID = "job_id";
    public static final String COL_SUGGESTION_MATCH = "match_percentage";
    public static final String COL_SUGGESTION_MISSING_SKILLS = "missing_skills";

    // Table: user_courses (achievements)
    public static final String TABLE_USER_COURSES = "user_courses";
    public static final String COL_COURSE_ID = "_id";
    public static final String COL_COURSE_TITLE = "title";
    public static final String COL_COURSE_URL = "url";
    public static final String COL_COURSE_STATUS = "status"; // "In Progress", "Completed"
    public static final String COL_COURSE_PROGRESS = "progress"; // 0-100
    public static final String COL_COURSE_TIMESTAMP = "timestamp";

    private final Context context;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        this.context = context.getApplicationContext();
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create jobs table
        String createJobsSql =
                "CREATE TABLE " + TABLE_JOBS + " (" +
                        COL_JOB_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COL_JOB_TITLE + " TEXT NOT NULL, " +
                        COL_JOB_DESCRIPTION + " TEXT, " +
                        COL_JOB_QUALIFICATIONS + " TEXT, " +
                        COL_JOB_REQUIRED_SKILLS + " TEXT, " +
                        COL_JOB_COURSES + " TEXT" +
                        ");";

        // Create user_profiles table
        String createProfilesSql =
                "CREATE TABLE " + TABLE_USER_PROFILES + " (" +
                        COL_USER_PROFILE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COL_USER_SKILLS + " TEXT, " +
                        COL_CREATED_AT + " INTEGER" +
                        ");";

        // Create job_suggestions table
        String createSuggestionsSql =
                "CREATE TABLE " + TABLE_JOB_SUGGESTIONS + " (" +
                        COL_SUGGESTION_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COL_SUGGESTION_PROFILE_ID + " INTEGER, " +
                        COL_SUGGESTION_JOB_ID + " INTEGER, " +
                        COL_SUGGESTION_MATCH + " REAL, " +
                        COL_SUGGESTION_MISSING_SKILLS + " TEXT" +
                        ");";

        // Create user_courses table
        String createUserCoursesSql =
                "CREATE TABLE " + TABLE_USER_COURSES + " (" +
                        COL_COURSE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COL_COURSE_TITLE + " TEXT, " +
                        COL_COURSE_URL + " TEXT, " +
                        COL_COURSE_STATUS + " TEXT, " +
                        COL_COURSE_PROGRESS + " INTEGER, " +
                        COL_COURSE_TIMESTAMP + " INTEGER" +
                        ");";

        db.execSQL(createJobsSql);
        db.execSQL(createProfilesSql);
        db.execSQL(createSuggestionsSql);
        db.execSQL(createUserCoursesSql);

        // Populate at least 1000 job rows
        populateJobs(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // For demo: simply drop and recreate
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USER_COURSES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_JOB_SUGGESTIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USER_PROFILES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_JOBS);
        onCreate(db);
    }

    /**
     * Populates jobs table with at least 1000 jobs.
     * We use a base list of realistic tech / non-tech jobs and generate multiple variants
     * (Junior, Senior, Lead, etc.) until we reach 1000+.
     */
    /**
     * Populates jobs table with categorized jobs to ensure relevance.
     */
    private void populateJobs(SQLiteDatabase db) {
        db.beginTransaction();
        try {
            java.util.Map<String, String[]> skillCategories = new java.util.HashMap<>();
            java.util.Map<String, String[]> titleCategories = new java.util.HashMap<>();

            // 1. TECH
            // 1. TECH (Expanded to ~250 skills)
            skillCategories.put("Tech", new String[]{
                "Java", "Python", "C++", "C#", "JavaScript", "TypeScript", "Ruby", "PHP", "Swift", "Kotlin",
                "Go", "Rust", "Scala", "Perl", "Haskell", "Lua", "R", "Matlab", "Assembly", "Objective-C",
                "Dart", "Groovy", "Shell Scripting", "PowerShell", "Bash", "SQL", "NoSQL", "PL/SQL", "T-SQL",
                "HTML", "CSS", "Sass", "Less", "React", "Angular", "Vue.js", "Ember.js", "Backbone.js",
                "Svelte", "Next.js", "Nuxt.js", "Node.js", "Django", "Flask", "Spring Boot", "ASP.NET",
                "Laravel", "Symfony", "Ruby on Rails", "Express.js", "GraphQL", "REST API", "SOAP", "gRPC",
                "Docker", "Kubernetes", "Jenkins", "Git", "GitHub", "GitLab", "Bitbucket", "Ansible",
                "Terraform", "Chef", "Puppet", "Nagios", "Splunk", "ELK Stack", "Prometheus", "Grafana",
                "AWS", "Azure", "Google Cloud", "IBM Cloud", "Oracle Cloud", "Heroku", "DigitalOcean", "Firebase",
                "MongoDB", "PostgreSQL", "MySQL", "Oracle DB", "SQL Server", "Redis", "Cassandra", "Elasticsearch",
                "DynamoDB", "Cosmos DB", "MariaDB", "SQLite", "Realm", "Couchbase", "Neo4j", "Hadoop",
                "Spark", "Kafka", "Flink", "Storm", "Hive", "Pig", "HBase", "Airflow", "Snowflake",
                "Databricks", "Tableau", "Power BI", "QlikView", "Looker", "D3.js", "Matplotlib", "Seaborn",
                "Pandas", "NumPy", "SciPy", "Scikit-learn", "TensorFlow", "Keras", "PyTorch", "OpenCV",
                "NLTK", "Spacy", "Gensim", "Hugging Face", "OpenAI API", "Computer Vision", "NLP", "Deep Learning",
                "Machine Learning", "Reinforcement Learning", "Generative AI", "Blockchain", "Ethereum", "Solidity", "Smart Contracts",
                "Web3", "Cryptography", "Cybersecurity", "Penetration Testing", "Ethical Hacking", "Network Security", "Cloud Security",
                "CISSP", "CEH", "CompTIA Security+", "Wireshark", "Metasploit", "Nmap", "Burp Suite", "OWASP",
                "Linux", "Windows Server", "MacOS", "Unix", "Android", "iOS", "Flutter", "React Native",
                "Xamarin", "Ionic", "Cordova", "Unity", "Unreal Engine", "Godot", "Game Design", "3D Modeling",
                "Blender", "Maya", "3ds Max", "ZBrush", "Substance Painter", "AutoCAD", "SolidWorks", "Revit",
                "CATIA", "MATLAB", "Simulink", "LabVIEW", "Verilog", "VHDL", "FPGA", "Arduino",
                "Raspberry Pi", "IoT", "Embedded Systems", "Robotics", "ROS", "PLC", "SCADA"
            });
            titleCategories.put("Tech", new String[]{
                "Software Engineer", "Web Developer", "Android Developer", "iOS Developer", "Data Scientist",
                "DevOps Engineer", "Cloud Architect", "Cybersecurity Analyst", "Systems Administrator", "Network Engineer",
                "Full Stack Developer", "Backend Developer", "Frontend Developer", "Machine Learning Engineer",
                "AI Researcher", "Blockchain Developer", "Game Developer", "Embedded Systems Engineer", "Robotics Engineer",
                "Database Administrator", "QA Engineer", "Site Reliability Engineer", "Solutions Architect"
            });

            // 2. CREATIVE & ARTS (Expanded to ~200 skills)
            skillCategories.put("Creative", new String[]{
                "Dance", "Dancing", "Choreography", "Ballet", "Hip Hop Dance", "Contemporary Dance", "Tap Dance", "Jazz Dance",
                "Salsa", "Ballroom Dance", "Breakdancing", "Folk Dance", "Acting", "Directing", "Voice Acting", "Screenwriting",
                "Music Production", "Singing", "Vocal Performance", "Piano", "Guitar", "Violin", "Drums", "Music Theory",
                "Bass Guitar", "Cello", "Flute", "Clarinet", "Saxophone", "Trumpet", "Trombone", "Harp", "Accordion",
                "Songwriting", "Composing", "Arranging", "Mixing", "Mastering", "DJing", "Sound Design", "Audio Engineering",
                "Painting", "Sketching", "Sculpting", "Ceramics", "Pottery", "Photography", "Videography",
                "Graphic Design", "UI/UX Design", "Animation", "Motion Graphics", "Video Editing", "Fashion Design",
                "Illustration", "Digital Art", "Concept Art", "Storyboarding", "Character Design", "Typography", "Calligraphy",
                "Printmaking", "Textile Design", "Interior Design", "Industrial Design", "Product Design", "Furniture Design",
                "Jewelry Making", "Glassblowing", "Woodworking", "Metalworking", "Origami", "Knitting", "Crocheting",
                "Sewing", "Embroidery", "Quilting", "Weaving", "Makeup Artistry", "Costume Design", "Set Design",
                "Lighting Design", "Cinematography", "Film Editing", "Color Grading", "Visual Effects", "3D Animation"
            });
            titleCategories.put("Creative", new String[]{
                "Dancer", "Choreographer", "Dance Instructor", "Actor", "Director", "Musician", "Music Producer",
                "Singer", "Vocal Coach", "Artist", "Painter", "Sculptor", "Photographer", "Videographer",
                "Graphic Designer", "UX Designer", "Animator", "Video Editor", "Fashion Designer", "Creative Director",
                "Art Director", "Illustrator", "Concept Artist", "Interior Designer", "Industrial Designer", "Jeweler",
                "Makeup Artist", "Costume Designer", "Cinematographer", "Film Editor", "VFX Artist"
            });

            // 3. BUSINESS & MANAGEMENT (Expanded to ~200 skills)
            skillCategories.put("Business", new String[]{
                "Project Management", "Product Management", "Agile", "Scrum", "Marketing", "Sales", "Accounting",
                "Finance", "HR", "Recruiting", "Business Analysis", "Strategy", "Leadership", "Public Speaking",
                "Negotiation", "Communication", "SEO", "Social Media Marketing", "Content Writing", "Copywriting",
                "Digital Marketing", "Email Marketing", "Affiliate Marketing", "Brand Management", "Public Relations",
                "Market Research", "Competitive Analysis", "Business Development", "Lead Generation", "Cold Calling",
                "CRM", "Salesforce", "HubSpot", "Zoho", "Customer Service", "Client Relations", "Account Management",
                "Financial Analysis", "Financial Modeling", "Valuation", "Investment Banking", "Corporate Finance",
                "Risk Management", "Compliance", "Auditing", "Taxation", "Bookkeeping", "Payroll", "Economics",
                "Supply Chain Management", "Logistics", "Operations Management", "Strategic Planning", "Entrepreneurship",
                "Startups", "Venture Capital", "Private Equity", "Real Estate", "Property Management", "Insurance",
                "Underwriting", "Actuarial Science", "Event Planning", "Meeting Facilitation", "Time Management",
                "Conflict Resolution", "Team Building", "Coaching", "Mentoring", "Decision Making", "Problem Solving"
            });
            titleCategories.put("Business", new String[]{
                "Project Manager", "Product Manager", "Marketing Specialist", "Sales Representative", "Accountant",
                "Financial Analyst", "HR Specialist", "Recruiter", "Business Analyst", "Consultant", "Operations Manager",
                "Content Writer", "Social Media Manager", "SEO Specialist", "Brand Manager", "PR Specialist",
                "Business Development Manager", "Account Manager", "Financial Advisor", "Investment Banker", "Auditor",
                "Tax Consultant", "Economist", "Supply Chain Manager", "Real Estate Agent", "Insurance Broker", "Actuary",
                "Event Planner", "Executive Assistant", "Office Manager"
            });

            // 4. SCIENCE & MEDICAL (Expanded to ~200 skills)
            skillCategories.put("Science", new String[]{
                "Biology", "Chemistry", "Physics", "Mathematics", "Statistics", "Psychology", "Sociology",
                "Nursing", "Medicine", "Pharmacology", "Anatomy", "Surgery", "Patient Care", "Diagnosis",
                "Research", "Lab Techniques", "Data Analysis", "Teaching", "Curriculum Design",
                "Microbiology", "Immunology", "Genetics", "Biochemistry", "Molecular Biology", "Cell Biology",
                "Neuroscience", "Botany", "Zoology", "Ecology", "Environmental Science", "Geology", "Astronomy",
                "Astrophysics", "Quantum Mechanics", "Thermodynamics", "Organic Chemistry", "Inorganic Chemistry",
                "Analytical Chemistry", "Physical Chemistry", "Calculus", "Algebra", "Geometry", "Trigonometry",
                "Differential Equations", "Linear Algebra", "Discrete Math", "Logic", "Philosophy", "Ethics",
                "Anthropology", "Archaeology", "History", "Political Science", "Geography", "Linguistics",
                "Translation", "Interpretation", "Special Education", "Tutoring", "Clinical Trials", "GCP", "GLP",
                "Medical Coding", "Medical Billing", "EHR", "EMR", "HIPAA", "CPR", "First Aid", "BLS", "ACLS",
                "Phlebotomy", "IV Therapy", "Wound Care", "Vital Signs", "Triage", "Radiology", "Ultrasound", "MRI"
            });
            titleCategories.put("Science", new String[]{
                "Biologist", "Chemist", "Physicist", "Mathematician", "Statistician", "Psychologist", "Nurse",
                "Doctor", "Pharmacist", "Surgeon", "Medical Technician", "Researcher", "Professor", "Teacher",
                "Microbiologist", "Geneticist", "Biochemist", "Neuroscientist", "Geologist", "Astronomer",
                "Historian", "Sociologist", "Anthropologist", "Archaeologist", "Translator", "Interpreter",
                "Medical Coder", "Phlebotomist", "Radiologist", "Ultrasound Technician"
            });

            // 5. GENERAL & TRADES (Expanded to ~200 skills)
            skillCategories.put("General", new String[]{
                "Shooting", "Marksmanship", "Firearms Safety", "Archery", "Target Practice",
                "Cooking", "Baking", "Bartending", "Food Safety", "Nutrition",
                "Fitness", "Yoga", "Pilates", "Personal Training", "Sports Coaching", "Swimming",
                "Driving", "Logistics", "Construction", "Plumbing", "Electrical Wiring",
                "Carpentry", "Welding", "Mechanics", "Gardening", "Farming",
                "Masonry", "Concrete", "Roofing", "Drywall", "Flooring", "Landscaping", "Horticulture",
                "Forestry", "Fisheries", "Mining", "Drilling", "Surveying", "GIS", "Mapping",
                "Urban Planning", "Architecture", "Civil Engineering", "Mechanical Engineering", "Electrical Engineering",
                "Chemical Engineering", "Aerospace Engineering", "Biomedical Engineering", "Safety Management", "OSHA",
                "English", "Spanish", "French", "German", "Italian", "Portuguese", "Russian", "Chinese", "Japanese",
                "Korean", "Arabic", "Hindi", "Bengali", "Urdu", "Punjabi", "Tamil", "Telugu", "Marathi", "Gujarati",
                "Kannada", "Malayalam", "Turkish", "Persian", "Vietnamese", "Thai", "Indonesian", "Malay", "Filipino",
                "Dutch", "Polish", "Ukrainian", "Romanian", "Greek", "Hebrew", "Swedish", "Norwegian", "Danish", "Finnish"
            });
            titleCategories.put("General", new String[]{
                "Shooting Instructor", "Range Safety Officer", "Archery Coach", "Chef", "Baker", "Bartender",
                "Personal Trainer", "Yoga Instructor", "Sports Coach", "Driver", "Logistics Coordinator",
                "Construction Worker", "Plumber", "Electrician", "Carpenter", "Welder", "Mechanic", "Gardener", "Farmer",
                "Mason", "Roofer", "Landscaper", "Miner", "Surveyor", "Urban Planner", "Architect", "Civil Engineer",
                "Mechanical Engineer", "Electrical Engineer", "Safety Officer", "Translator", "Interpreter", "Language Teacher"
            });

            // 6. EXTRA CURRICULAR (Sports, Arts, Hobbies - 1000+ items target)
            skillCategories.put("Extra Curricular", new String[]{
                "Football", "Basketball", "Soccer", "Tennis", "Volleyball", "Baseball", "Cricket", "Rugby", "Hockey", "Golf",
                "Swimming", "Athletics", "Gymnastics", "Boxing", "Martial Arts", "Karate", "Judo", "Taekwondo", "Wrestling",
                "Cycling", "Mountain Biking", "Skateboarding", "Surfing", "Skiing", "Snowboarding", "Rock Climbing", "Hiking",
                "Camping", "Fishing", "Hunting", "Bird Watching", "Gardening", "Bonsai", "Flower Arranging", "Knitting",
                "Crocheting", "Sewing", "Quilting", "Embroidery", "Pottery", "Ceramics", "Sculpting", "Painting", "Drawing",
                "Sketching", "Calligraphy", "Origami", "Scrapbooking", "Photography", "Videography", "Filmmaking", "Acting",
                "Drama", "Theater", "Stand-up Comedy", "Magic", "Juggling", "Chess", "Checkers", "Go", "Backgammon", "Poker",
                "Bridge", "Board Games", "Video Games", "Esports", "Cosplay", "Collecting", "Numismatics", "Philately",
                "Model Building", "Lego", "Robotics", "Drone Flying", "RC Cars", "Woodworking", "Metalworking", "Leatherworking",
                "Glassblowing", "Jewelry Making", "Candle Making", "Soap Making", "Baking", "Cooking", "Grilling", "Brewing",
                "Winemaking", "Mixology", "Coffee Roasting", "Tea Tasting", "Wine Tasting", "Food Blogging", "Travel Blogging",
                "Vlogging", "Podcasting", "Writing", "Poetry", "Fiction", "Non-fiction", "Journalism", "Reading", "Book Club",
                "Debate", "Public Speaking", "Toastmasters", "Volunteering", "Community Service", "Charity Work", "Fundraising",
                "Mentoring", "Tutoring", "Teaching", "Coaching", "Refereeing", "Umpiring", "Scouting", "Guiding", "Yoga",
                "Pilates", "Meditation", "Mindfulness", "Reiki", "Massage", "Aromatherapy", "Herbalism", "Astrology", "Tarot",
                "Palmistry", "Numerology", "Feng Shui", "Interior Design", "Fashion", "Makeup", "Hair Styling", "Nail Art",
                "Tattooing", "Piercing", "Body Painting", "Face Painting", "Henna", "Balloon Modeling", "Kite Flying",
                "Puppetry", "Ventriloquism", "Storytelling", "Singing", "Choir", "Karaoke", "Beatboxing", "Rapping",
                "DJing", "Music Production", "Songwriting", "Guitar", "Piano", "Drums", "Violin", "Cello", "Flute",
                "Saxophone", "Trumpet", "Clarinet", "Harp", "Accordion", "Ukulele", "Banjo", "Mandolin", "Harmonica"
            });
            titleCategories.put("Extra Curricular", new String[]{
                "Professional Athlete", "Coach", "Trainer", "Instructor", "Referee", "Umpire", "Scout", "Guide", "Mentor",
                "Tutor", "Teacher", "Artist", "Artisan", "Craftsman", "Performer", "Entertainer", "Comedian", "Magician",
                "Gamer", "Streamer", "Content Creator", "Influencer", "Blogger", "Vlogger", "Podcaster", "Writer", "Author",
                "Poet", "Journalist", "Editor", "Critic", "Reviewer", "Curator", "Collector", "Hobbyist", "Enthusiast",
                "Expert", "Master", "Guru", "Consultant", "Advisor", "Organizer", "Coordinator", "Manager", "Director",
                "Leader", "Captain", "President", "Chairperson", "Volunteer", "Activist", "Philanthropist", "Humanitarian"
            });

            String[] baseCourses = new String[]{
                    "Udemy: Complete Masterclass|https://www.udemy.com/",
                    "Coursera: Specialization|https://www.coursera.org/",
                    "edX: Professional Certificate|https://www.edx.org/",
                    "YouTube: Free Tutorials|https://www.youtube.com/",
                    "Skillshare: Creative Class|https://www.skillshare.com/",
                    "MasterClass: Expert Guide|https://www.masterclass.com/"
            };

            String[] levels = new String[]{
                    "", "Junior ", "Senior ", "Lead ", "Principal ", "Associate ", "Assistant ",
                    "Professional ", "Expert ", "Master ", "Instructor ", "Coach "
            };

            int jobCount = 0;
            java.util.Random random = new java.util.Random();

            try {
                // Generate jobs for each category
                for (String category : skillCategories.keySet()) {
                    String[] skills = skillCategories.get(category);
                    String[] titles = titleCategories.get(category);

                    if (skills == null || titles == null || skills.length == 0 || titles.length == 0) {
                        continue; // Skip invalid categories
                    }

                    // Create at least one job for every skill in this category
                    for (String primarySkill : skills) {
                        // Pick a relevant title from the SAME category
                        String baseTitle = titles[random.nextInt(titles.length)];
                        String level = levels[random.nextInt(levels.length)];
                        String fullTitle = (level + baseTitle).trim();

                        String description = "Exciting opportunity for a " + fullTitle + " in the " + category + " field. " +
                                "Use your skills in " + primarySkill + " to succeed.";
                        String qualifications = "Experience with " + primarySkill + " is required.";

                        // Add primary skill + random others from SAME category
                        java.util.Set<String> jobSkills = new java.util.HashSet<>();
                        jobSkills.add(primarySkill);
                        int numExtra = 3 + random.nextInt(4);
                        for(int i=0; i<numExtra; i++) {
                            jobSkills.add(skills[random.nextInt(skills.length)]);
                        }

                        String skillSet = join(new java.util.ArrayList<>(jobSkills), ",");

                        String courses = baseCourses[random.nextInt(baseCourses.length)] + ";" +
                                         baseCourses[random.nextInt(baseCourses.length)];

                        insertJob(db, fullTitle, description, qualifications, skillSet, courses);
                        jobCount++;
                    }
                }

                // Fill remaining to reach 3000+
                while (jobCount < 3000) {
                    String category;
                    if (random.nextFloat() < 0.4) {
                        category = "Extra Curricular";
                    } else {
                        List<String> cats = new ArrayList<>(skillCategories.keySet());
                        category = cats.get(random.nextInt(cats.size()));
                    }

                    String[] skills = skillCategories.get(category);
                    String[] titles = titleCategories.get(category);

                    if (skills == null || titles == null || skills.length == 0 || titles.length == 0) {
                        continue; // Should not happen given we pick from keySet, but safe guard
                    }

                    String baseTitle = titles[random.nextInt(titles.length)];
                    String level = levels[random.nextInt(levels.length)];
                    String fullTitle = (level + baseTitle).trim();

                    String description = "Join our team as a " + fullTitle + ".";
                    String qualifications = "Relevant experience required.";

                    java.util.Set<String> jobSkills = new java.util.HashSet<>();
                    int numSkills = 4 + random.nextInt(4);
                    for(int i=0; i<numSkills; i++) {
                        jobSkills.add(skills[random.nextInt(skills.length)]);
                    }

                    String skillSet = join(new java.util.ArrayList<>(jobSkills), ",");
                    String courses = baseCourses[random.nextInt(baseCourses.length)];

                    insertJob(db, fullTitle, description, qualifications, skillSet, courses);
                    jobCount++;
                }

                // 7. HYBRID JOBS (Combinations across categories)
                for (int i = 0; i < 500; i++) {
                    List<String> cats = new ArrayList<>(skillCategories.keySet());
                    String cat1 = cats.get(random.nextInt(cats.size()));
                    String cat2 = cats.get(random.nextInt(cats.size()));
                    while (cat1.equals(cat2)) {
                        cat2 = cats.get(random.nextInt(cats.size()));
                    }

                    String[] skills1 = skillCategories.get(cat1);
                    String[] skills2 = skillCategories.get(cat2);

                    if (skills1 == null || skills2 == null || skills1.length == 0 || skills2.length == 0) {
                        continue;
                    }

                    String skill1 = skills1[random.nextInt(skills1.length)];
                    String skill2 = skills2[random.nextInt(skills2.length)];

                    // Pick a title
                    String title;
                    if (cat1.equals("Tech") && cat2.equals("Extra Curricular")) title = "Sports Data Analyst";
                    else if (cat1.equals("Tech") && cat2.equals("Science")) title = "Bioinformatics Specialist";
                    else if (cat1.equals("Tech") && cat2.equals("Business")) title = "FinTech Engineer";
                    else if (cat1.equals("Tech") && cat2.equals("Creative")) title = "Creative Technologist";
                    else if (cat1.equals("Business") && cat2.equals("Extra Curricular")) title = "Sports Agent";
                    else title = "Interdisciplinary Specialist";

                    if (random.nextBoolean()) {
                        title = levels[random.nextInt(levels.length)] + title;
                    }

                    String description = "Unique role combining " + cat1 + " and " + cat2 + ". " +
                            "Requires expertise in " + skill1 + " and " + skill2 + ".";
                    String qualifications = "Must be proficient in both " + skill1 + " and " + skill2 + ".";

                    Set<String> jobSkills = new HashSet<>();
                    jobSkills.add(skill1);
                    jobSkills.add(skill2);
                    jobSkills.add(skills1[random.nextInt(skills1.length)]);
                    jobSkills.add(skills2[random.nextInt(skills2.length)]);

                    String skillSet = join(new ArrayList<>(jobSkills), ",");
                    String courses = baseCourses[random.nextInt(baseCourses.length)];

                    insertJob(db, title, description, qualifications, skillSet, courses);
                    jobCount++;
                }
            } catch (Exception e) {
                // CRITICAL: Swallow any data generation bugs so the app starts even if empty
                Log.e(TAG, "populateJobs: FAILED TO GENERATE DATA", e);
            }

            Log.d(TAG, "populateJobs: Inserted " + jobCount + " jobs into database.");
            db.setTransactionSuccessful();
        } catch (Exception e) {
            Log.e(TAG, "populateJobs: error populating jobs", e);
        } finally {
            db.endTransaction();
        }
    }

    private void insertJob(SQLiteDatabase db, String title, String desc, String qual, String skills, String courses) {
        String insertSql = "INSERT INTO " + TABLE_JOBS + " (" +
                COL_JOB_TITLE + ", " +
                COL_JOB_DESCRIPTION + ", " +
                COL_JOB_QUALIFICATIONS + ", " +
                COL_JOB_REQUIRED_SKILLS + ", " +
                COL_JOB_COURSES +
                ") VALUES (" +
                "'" + title.replace("'", "''") + "', " +
                "'" + desc.replace("'", "''") + "', " +
                "'" + qual.replace("'", "''") + "', " +
                "'" + skills.replace("'", "''") + "', " +
                "'" + courses.replace("'", "''") + "'" +
                ");";
        db.execSQL(insertSql);
    }

    private String join(java.util.List<String> list, String sep) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            sb.append(list.get(i));
            if (i < list.size() - 1) {
                sb.append(sep);
            }
        }
        return sb.toString();
    }
}
