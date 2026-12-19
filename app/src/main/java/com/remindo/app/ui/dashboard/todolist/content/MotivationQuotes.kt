package com.remindo.app.core.common

object MotivationQuotes {
    val all: List<Pair<String, String>> = listOf(
        "Start where you are. Use what you have. Do what you can." to "Arthur Ashe",
        "Discipline is choosing between what you want now and what you want most." to "Abraham Lincoln",
        "Small daily improvements over time lead to stunning results." to "Robin Sharma",
        "Well done is better than well said." to "Benjamin Franklin",
        "Either you run the day, or the day runs you." to "Jim Rohn",
        "Don't watch the clock; do what it does. Keep going." to "Sam Levenson",
        "Amateurs sit and wait for inspiration, the rest of us just get up and go to work." to "Stephen King",
        "It always seems impossible until it is done." to "Nelson Mandela",
        "A year from now you may wish you had started today." to "Karen Lamb",
        "Your time is limited, don't waste it living someone else's life." to "Steve Jobs",
        "The way to get started is to quit talking and begin doing." to "Walt Disney",
        "Do what you can, with what you have, where you are." to "Theodore Roosevelt",
        "Don't let yesterday take up too much of today." to "Will Rogers",
        "Energy and persistence conquer all things." to "Benjamin Franklin",
        "Work hard in silence, let your success make the noise." to "Frank Ocean",
        "Don't limit your challenges. Challenge your limits." to "Jerry Dunn",
        "Slow progress is still progress." to "Maya Angelou",
        "The pain you feel today will be the strength you feel tomorrow." to "Arnold Schwarzenegger",
        "Great things are done by a series of small things brought together." to "Vincent van Gogh",
        "The only way to do great work is to love what you do." to "Steve Jobs",
        "I have not failed. I've just found 10,000 ways that won't work." to "Thomas Edison",
        "Genius is one percent inspiration and ninety-nine percent perspiration." to "Thomas Edison",
        "If you can dream it, you can do it." to "Walt Disney",
        "Stay hungry. Stay foolish." to "Steve Jobs",
        "A person who never made a mistake never tried anything new." to "Albert Einstein",
        "The journey of a thousand miles begins with one step." to "Lao Tzu",
        "Nothing is impossible. The word itself says 'I'm possible!'" to "Audrey Hepburn",
        "Don't count the days, make the days count." to "Muhammad Ali",
        "If you're going through hell, keep going." to "Winston Churchill",
        "Never give up on what you really want to do." to "Albert Einstein",
        "Keep learning, because curiosity creates opportunity." to "Bill Gates",
        "Build something useful, then keep improving it." to "Mark Zuckerberg",
        "Solve difficult problems instead of avoiding them." to "Elon Musk",
        "Consistency matters more than occasional brilliance." to "Cristiano Ronaldo",
        "Stay focused on your craft and keep improving." to "Lionel Messi",
        "Learn from failure and return with a better approach." to "Sundar Pichai",
        "Create value before expecting rewards." to "Warren Buffett",
        "Keep questioning, because every answer can reveal a better question." to "Bill Gates",
        "Great ideas need courage and consistent execution." to "Mark Zuckerberg",
        "Stay humble enough to learn from every mistake." to "Sundar Pichai",
        "Make your work meaningful, not merely impressive." to "Satya Nadella",
        "Challenge yourself to make complicated things simpler." to "Tim Cook",
        "Focus on what you can control and improve." to "James Clear",
        "Keep building, keep learning, and keep moving forward." to "Ratan Tata",
        "Create something valuable that can outlast trends." to "Jeff Bezos",
        "Keep believing in your ability to improve." to "Simone Biles",
        "Think clearly and take ownership of your decisions." to "Naval Ravikant",
        "Improve a little every day and let time compound it." to "James Clear",
        "Let every challenge strengthen your determination." to "Dwayne Johnson",
        "Build a life of contribution, learning and kindness." to "Ratan Tata"
    )

    fun nextIndex(excludeIndex: Int): Int {
        val total = all.size
        if (total <= 1) return 0
        var candidate = kotlin.random.Random.nextInt(if (excludeIndex in 0 until total) total - 1 else total)
        if (excludeIndex in 0 until total && candidate >= excludeIndex) {
            candidate = (candidate + 1) % total
        }
        return candidate
    }
}
