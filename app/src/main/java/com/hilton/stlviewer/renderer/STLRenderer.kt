package com.hilton.stlviewer.renderer


import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.hilton.stlviewer.model.Mesh
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10



class STLRenderer : GLSurfaceView.Renderer {


    private var vertexBuffer: FloatBuffer? = null

    private var normalBuffer: FloatBuffer? = null


    private var vertexCount = 0



    private var program = 0


    private var positionHandle = 0

    private var normalHandle = 0

    private var matrixHandle = 0

    private var colorHandle = 0





    private var rotateX = 35f

    private var rotateY = 45f


    private var distance = 2.8f





    private val projection =
        FloatArray(16)


    private val view =
        FloatArray(16)


    private val model =
        FloatArray(16)


    private val mvp =
        FloatArray(16)







    private val vertexShader =
        """
        uniform mat4 uMVPMatrix;


        attribute vec4 vPosition;

        attribute vec3 vNormal;


        varying float vLight;



        void main()
        {

            vec3 lightDirection =
            normalize(
                vec3(
                    0.4,
                    0.8,
                    1.0
                )
            );



            vLight =
            max(
                dot(
                    normalize(vNormal),
                    lightDirection
                ),
                0.25
            );



            gl_Position =
            uMVPMatrix *
            vPosition;

        }

        """.trimIndent()






    private val fragmentShader =
        """
        precision mediump float;


        uniform vec4 uColor;


        varying float vLight;



        void main()
        {

            gl_FragColor =
            vec4(
                uColor.rgb * vLight,
                1.0
            );

        }

        """.trimIndent()







    fun setMesh(
        mesh: Mesh
    )
    {


        val vertices =
            mesh.getVertexArray()



        val normals =
            mesh.getNormalArray()





        normalize(vertices)



        vertexCount =
            vertices.size / 3





        vertexBuffer =
            createBuffer(
                vertices
            )



        normalBuffer =
            createBuffer(
                normals
            )


    }









    private fun createBuffer(
        data: FloatArray
    ): FloatBuffer
    {


        val buffer =
            ByteBuffer
                .allocateDirect(
                    data.size * 4
                )
                .order(
                    ByteOrder.nativeOrder()
                )
                .asFloatBuffer()



        buffer.put(data)

        buffer.position(0)



        return buffer

    }









    private fun normalize(
        data: FloatArray
    )
    {


        if(data.isEmpty())
            return



        var minX =
            Float.MAX_VALUE

        var minY =
            Float.MAX_VALUE

        var minZ =
            Float.MAX_VALUE



        var maxX =
            -Float.MAX_VALUE

        var maxY =
            -Float.MAX_VALUE

        var maxZ =
            -Float.MAX_VALUE





        var i = 0


        while(i < data.size)
        {


            val x =
                data[i]


            val y =
                data[i+1]


            val z =
                data[i+2]




            if(x < minX)
                minX = x


            if(y < minY)
                minY = y


            if(z < minZ)
                minZ = z





            if(x > maxX)
                maxX = x


            if(y > maxY)
                maxY = y


            if(z > maxZ)
                maxZ = z



            i += 3

        }





        val centerX =
            (minX + maxX) / 2f


        val centerY =
            (minY + maxY) / 2f


        val centerZ =
            (minZ + maxZ) / 2f





        val size =
            maxOf(
                maxX-minX,
                maxY-minY,
                maxZ-minZ
            )



        val scale =
            2.2f / size





        i = 0



        while(i < data.size)
        {


            data[i] =
                (data[i]-centerX) * scale


            data[i+1] =
                (data[i+1]-centerY) * scale


            data[i+2] =
                (data[i+2]-centerZ) * scale



            i += 3


        }


    }









    fun rotate(
        dx: Float,
        dy: Float
    )
    {


        rotateY += dx

        rotateX += dy


    }








    fun zoom(
        value: Float
    )
    {


        distance +=
            value * 0.01f



        if(distance < 1.8f)
            distance = 1.8f



        if(distance > 8f)
            distance = 8f


    }







    fun resetView()
    {


        rotateX = 35f

        rotateY = 45f

        distance = 2.8f


    }









    override fun onSurfaceCreated(
        gl: GL10?,
        config: EGLConfig?
    )
    {


        GLES20.glClearColor(
            0f,
            0f,
            0f,
            1f
        )



        GLES20.glEnable(
            GLES20.GL_DEPTH_TEST
        )



        program =
            createProgram()



        positionHandle =
            GLES20.glGetAttribLocation(
                program,
                "vPosition"
            )


        normalHandle =
            GLES20.glGetAttribLocation(
                program,
                "vNormal"
            )



        matrixHandle =
            GLES20.glGetUniformLocation(
                program,
                "uMVPMatrix"
            )


        colorHandle =
            GLES20.glGetUniformLocation(
                program,
                "uColor"
            )


    }









    override fun onSurfaceChanged(
        gl: GL10?,
        width: Int,
        height: Int
    )
    {


        GLES20.glViewport(
            0,
            0,
            width,
            height
        )



        val ratio =
            width.toFloat() /
                    height.toFloat()



        Matrix.frustumM(
            projection,
            0,
            -ratio,
            ratio,
            -1f,
            1f,
            1f,
            50f
        )


    }









    override fun onDrawFrame(
        gl: GL10?
    )
    {


        GLES20.glClear(
            GLES20.GL_COLOR_BUFFER_BIT or
                    GLES20.GL_DEPTH_BUFFER_BIT
        )



        if(vertexBuffer == null)
            return





        Matrix.setLookAtM(

            view,
            0,

            0f,
            0.8f,
            distance,


            0f,
            0f,
            0f,


            0f,
            1f,
            0f

        )





        Matrix.setIdentityM(
            model,
            0
        )



        Matrix.rotateM(
            model,
            0,
            rotateX,
            1f,
            0f,
            0f
        )



        Matrix.rotateM(
            model,
            0,
            rotateY,
            0f,
            1f,
            0f
        )






        val temp =
            FloatArray(16)



        Matrix.multiplyMM(
            temp,
            0,
            view,
            0,
            model,
            0
        )



        Matrix.multiplyMM(
            mvp,
            0,
            projection,
            0,
            temp,
            0
        )





        GLES20.glUseProgram(
            program
        )



        GLES20.glUniformMatrix4fv(
            matrixHandle,
            1,
            false,
            mvp,
            0
        )






        // WARNA CUBE

        GLES20.glUniform4f(
            colorHandle,
            0.05f,
            0.45f,
            1f,
            1f
        )






        GLES20.glEnableVertexAttribArray(
            positionHandle
        )


        GLES20.glVertexAttribPointer(
            positionHandle,
            3,
            GLES20.GL_FLOAT,
            false,
            0,
            vertexBuffer
        )






        GLES20.glEnableVertexAttribArray(
            normalHandle
        )


        GLES20.glVertexAttribPointer(
            normalHandle,
            3,
            GLES20.GL_FLOAT,
            false,
            0,
            normalBuffer
        )






        GLES20.glDrawArrays(
            GLES20.GL_TRIANGLES,
            0,
            vertexCount
        )






        GLES20.glDisableVertexAttribArray(
            positionHandle
        )


        GLES20.glDisableVertexAttribArray(
            normalHandle
        )


    }









    private fun createProgram(): Int
    {


        val vs =
            loadShader(
                GLES20.GL_VERTEX_SHADER,
                vertexShader
            )


        val fs =
            loadShader(
                GLES20.GL_FRAGMENT_SHADER,
                fragmentShader
            )



        return GLES20.glCreateProgram()
            .also {


                GLES20.glAttachShader(
                    it,
                    vs
                )


                GLES20.glAttachShader(
                    it,
                    fs
                )


                GLES20.glLinkProgram(
                    it
                )


            }


    }









    private fun loadShader(
        type: Int,
        source: String
    ): Int
    {


        val shader =
            GLES20.glCreateShader(
                type
            )



        GLES20.glShaderSource(
            shader,
            source
        )



        GLES20.glCompileShader(
            shader
        )



        return shader

    }


}