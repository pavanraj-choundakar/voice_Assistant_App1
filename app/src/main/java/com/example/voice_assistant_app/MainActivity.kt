package com.example.voice_assistant_app

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.location.Geocoder
import android.media.AudioManager
import android.net.Uri
import android.net.wifi.WifiManager
import android.os.Bundle
import android.provider.Settings
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.telephony.SmsManager
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.lang.Compiler.enable
import java.text.DecimalFormat
import java.util.Locale

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {


    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var speechRecognizer: SpeechRecognizer
    private lateinit var audioManager: AudioManager
    private lateinit var tts: TextToSpeech
    private lateinit var tvOutput: TextView
    var lat: String? = null
    var log: String? = null
    var address: String? =null

    var city: String?=null

   // val url = "https://api.openweathermap.org/data/2.5/weather"
    val appid = "344e1e820e1290966af44de92ac71502"

    private val PERMISSION_REQ = 100
    private val emergencyNumber = "8600092572" // Change to your emergency number
    private val emergencyContact = "8600092572" // Change to your contact number

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        tvOutput = findViewById(R.id.tvOutput)
        val btnStartVoice = findViewById<Button>(R.id.btnStartVoice)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        audioManager = getSystemService(AUDIO_SERVICE) as AudioManager
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)
        tts = TextToSpeech(this, this)


        val df: DecimalFormat = DecimalFormat("#.##")

        // Request all permissions
        ActivityCompat.requestPermissions(
            this, arrayOf(
                Manifest.permission.RECORD_AUDIO,
                Manifest.permission.CALL_PHONE,
                Manifest.permission.SEND_SMS,
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.CAMERA
            ), PERMISSION_REQ
        )

        btnStartVoice.setOnClickListener {
            startVoiceRecognition()
        }


    }

    // Initialize Text-to-Speech
    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts.language = Locale.ENGLISH
            tts.setSpeechRate(1.0f)
        }
    }


    private fun speak(text: String) {
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
    }

    private fun startVoiceRecognition() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.ENGLISH)
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak your command...")

        speechRecognizer.setRecognitionListener(object : android.speech.RecognitionListener {
            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (matches != null) {
                    val command = matches[0].lowercase(Locale.ROOT)
                    tvOutput.text = "You said: $command"

                    when {
                        command.contains("ring") -> setRingMode()
                        command.contains("silent") -> setSilentMode()
                        command.contains("location") -> sendLocationSMS()
                        command.contains("call") -> makeEmergencyCall()
                        command.contains("weather") -> getcurrentweather()
                        command.contains("wi-fi on") -> wifion()
                        command.contains("wi-fi off") ->wifion()
                        command.contains("torch on") -> tourchon(true)
                        command.contains("torch off") -> tourchon(false)
                        command.contains("live news") -> openyoutube()
                        else -> {
                            Toast.makeText(this@MainActivity, "Command not recognized", Toast.LENGTH_SHORT).show()
                            speak("Sorry, I didn't understand that command.")
                        }
                    }
                }
            }

            private fun openyoutube() {
//                val launchIntent = packageManager.getLaunchIntentForPackage("com.google.android.youtube")
//                if (launchIntent != null) {
//                    startActivity(launchIntent)
//                } else {
//                    // If YouTube not installed → open website
//                    val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com"))
//                    startActivity(browserIntent)
//                }

                val query = "news live"
                val url = "https://www.youtube.com/results?search_query=$query"

                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                intent.setPackage("com.google.android.youtube")

                try {
                    startActivity(intent) // Open in YouTube app
                } catch (e: Exception) {
                    // If YouTube app is not installed → open in browser
                    val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    startActivity(webIntent)
                }
            }

            private fun tourchon(status: Boolean) {
                val cameraManager = getSystemService(Context.CAMERA_SERVICE) as CameraManager
                val cameraId = cameraManager.cameraIdList.first {
                    cameraManager.getCameraCharacteristics(it)
                        .get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                }

                cameraManager.setTorchMode(cameraId, status)
            }


            private fun wifion() {
                val intent = Intent(Settings.ACTION_WIFI_SETTINGS)
                startActivity(intent)
                speak("Wifi Setting Open")
            }

            private fun getcurrentweather() {

                if (city!!.isEmpty()) {
                    Toast.makeText(applicationContext,city, Toast.LENGTH_LONG).show()
                } else {
                    val url =
                        "https://api.openweathermap.org/data/2.5/weather?q=$city&appid=344e1e820e1290966af44de92ac71502"
                    val stringRequest = StringRequest(
                        Request.Method.POST, url,
                        { response ->
                            if (response != null) {
                                try {
                                    val jsonObject = JSONObject(response)
                                    val jsonArray = jsonObject.getJSONArray("weather")
                                    val jsonObject1 = jsonArray.getJSONObject(0)
                                    val description = jsonObject1.getString("description")

                                    val jsonObject2 = jsonObject.getJSONObject("main")
                                    val temp = jsonObject2.getDouble("temp") - 273.15
                                    val cityName = jsonObject.getString("name")

                                    val output = "Current weather of $cityName\n" +
                                            "Temp: ${"%.2f".format(temp)}°C\n" +
                                            "Description: $description"

                                    Toast.makeText(applicationContext,output, Toast.LENGTH_LONG).show()
                                    speak(output)
//                                    txtResult.text = output
//                                    shareData(output)

                                } catch (e: JSONException) {
                                    e.printStackTrace()
                                }
                            } else {
                                Toast.makeText(
                                    this@MainActivity,
                                    "Response is null",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        },
                        { error ->
                            Toast.makeText(
                                this@MainActivity,
                                error.toString(),
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    )

                    val requestQueue = Volley.newRequestQueue(applicationContext)
                    requestQueue.add(stringRequest)
                }
            }

            override fun onError(error: Int) {
                Toast.makeText(this@MainActivity, "Voice error: $error", Toast.LENGTH_SHORT).show()
                speak("There was an error with voice recognition.")
            }

            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        speechRecognizer.startListening(intent)
    }

    private fun sendLocationSMS() {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return
        }
        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                val geocoder = Geocoder(applicationContext, Locale.getDefault())
                try {
                    val addresses =
                        geocoder.getFromLocation(location.latitude, location.longitude, 1)


                    lat = addresses?.get(0)!!.latitude.toString()
                    log = addresses[0]!!.longitude.toString()
                    address = addresses[0].getAddressLine(0)
                     city = addresses[0].locality

                    Toast.makeText(applicationContext, city.toString(), Toast.LENGTH_LONG).show()

                    val smsManager = SmsManager.getDefault() as SmsManager
                    smsManager.sendTextMessage(emergencyNumber,null,address,null,null)


//                    val sharedPreferences = getSharedPreferences(MY_PREFS_NAME, MODE_PRIVATE)
//                    val myEdit = sharedPreferences.edit()
//                    myEdit.putString("address",city)
//                    myEdit.apply()
//                    myEdit.commit()


                } catch (e: IOException) {
                    e.printStackTrace()
                }
            }
        }
    }

    private fun makeEmergencyCall() {
        val callIntent = Intent(Intent.ACTION_CALL)
        callIntent.data = Uri.parse("tel:$emergencyNumber")

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
            == PackageManager.PERMISSION_GRANTED
        ) {
            speak("Calling emergency number now.")
            startActivity(callIntent)
        } else {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CALL_PHONE), PERMISSION_REQ)
        }
    }

    private fun setRingMode() {
        audioManager.ringerMode = AudioManager.RINGER_MODE_NORMAL
        Toast.makeText(this, "Switched to Ring Mode 🔔", Toast.LENGTH_SHORT).show()
        speak("Your phone is now in ring mode.")
    }

    private fun setSilentMode() {
        audioManager.ringerMode = AudioManager.RINGER_MODE_SILENT
        Toast.makeText(this, "Switched to Silent Mode 🤫", Toast.LENGTH_SHORT).show()
        speak("Your phone is now in silent mode.")
    }

    override fun onDestroy() {
        super.onDestroy()
        tts.stop()
        tts.shutdown()
    }





}