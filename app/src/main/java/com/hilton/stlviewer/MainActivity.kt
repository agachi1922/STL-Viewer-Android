package com.hilton.stlviewer


import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.FrameLayout
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.hilton.stlviewer.parser.STLLoader
import com.hilton.stlviewer.renderer.STLGLSurfaceView



class MainActivity : AppCompatActivity() {


    private lateinit var glView: STLGLSurfaceView

    private lateinit var txtFile: TextView





    private val filePicker =
        registerForActivityResult(
            ActivityResultContracts.OpenDocument()
        )
        { uri: Uri? ->


            if(uri != null)
            {

                loadSTL(uri)

            }


        }








    override fun onCreate(
        savedInstanceState: Bundle?
    ) {


        super.onCreate(
            savedInstanceState
        )



        setContentView(
            R.layout.activity_main
        )





        val btnOpen =
            findViewById<Button>(
                R.id.btnOpen
            )



        val btnReset =
            findViewById<Button>(
                R.id.btnReset
            )



        txtFile =
            findViewById(
                R.id.txtFile
            )



        val container =
            findViewById<FrameLayout>(
                R.id.glContainer
            )






        glView =
            STLGLSurfaceView(
                this
            )



        container.addView(
            glView
        )






        btnOpen.setOnClickListener {


            filePicker.launch(

                arrayOf(

                    "model/stl",

                    "application/octet-stream",

                    "*/*"

                )

            )


        }







        btnReset.setOnClickListener {


            glView.renderer
                .resetView()



            glView.requestRender()


        }



    }









    private fun loadSTL(
        uri: Uri
    )
    {


        try {


            val inputStream =
                contentResolver
                    .openInputStream(uri)




            if(inputStream == null)
            {


                txtFile.text =
                    "File tidak dapat dibuka"


                return


            }






            val loader =
                STLLoader()



            val mesh =
                loader.load(
                    inputStream
                )



            inputStream.close()






            glView.renderer
                .setMesh(
                    mesh
                )



            glView.requestRender()






            txtFile.text =
                """
                STL berhasil dimuat
                
                Triangle : ${mesh.getTriangleCount()}
                
                Vertex : ${mesh.getVertexCount()}
                """.trimIndent()





        }
        catch(e:Exception)
        {


            txtFile.text =
                "Gagal membaca STL"



            e.printStackTrace()


        }


    }



}