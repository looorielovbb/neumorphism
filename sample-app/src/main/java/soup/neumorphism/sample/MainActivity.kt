package soup.neumorphism.sample

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import soup.neumorphism.sample.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.textview.setOnClickListener {
            binding.textview.text = listOf("Neumorphism", "in", "Android").random()
        }

        binding.button.setOnClickListener {
//            startActivity(Intent(this, ColorSampleActivity::class.java))
        }
        binding.cardview.setOnClickListener {

        }

        binding.pressedCard.setOnClickListener {

        }

        binding.flatCard.setOnClickListener {
//            startActivity(Intent(this, CardSampleActivity::class.java))
        }

        binding.pressedImageView.setOnClickListener {

        }

        binding.fab.setOnClickListener {
//            startActivity(Intent(this, ListSampleActivity::class.java))
        }
    }
}