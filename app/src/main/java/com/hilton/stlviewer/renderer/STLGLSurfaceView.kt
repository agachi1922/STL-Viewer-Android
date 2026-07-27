package com.hilton.stlviewer.renderer


import android.content.Context
import android.opengl.GLSurfaceView
import android.view.MotionEvent
import kotlin.math.sqrt



class STLGLSurfaceView(
    context: Context
) : GLSurfaceView(context) {



    val renderer =
        STLRenderer()





    private var previousX = 0f

    private var previousY = 0f



    private var mode = 0



    private var oldDistance = 0f







    init {


        setEGLContextClientVersion(
            2
        )



        setRenderer(
            renderer
        )



        renderMode =
            RENDERMODE_WHEN_DIRTY


    }









    override fun onTouchEvent(
        event: MotionEvent
    ): Boolean {



        when(event.actionMasked)
        {



            MotionEvent.ACTION_DOWN ->
            {


                previousX =
                    event.x


                previousY =
                    event.y


                mode = 1


            }







            MotionEvent.ACTION_POINTER_DOWN ->
            {


                oldDistance =
                    spacing(event)



                mode = 2


            }







            MotionEvent.ACTION_MOVE ->
            {


                if(mode == 1)
                {



                    val dx =
                        event.x -
                                previousX



                    val dy =
                        event.y -
                                previousY





                    renderer.rotate(
                        dx,
                        dy
                    )





                    previousX =
                        event.x



                    previousY =
                        event.y



                    requestRender()


                }






                if(mode == 2)
                {


                    val newDistance =
                        spacing(event)



                    val difference =
                        newDistance -
                                oldDistance




                    renderer.zoom(
                        difference
                    )



                    oldDistance =
                        newDistance




                    requestRender()


                }



            }








            MotionEvent.ACTION_UP,
            MotionEvent.ACTION_CANCEL ->
            {


                mode = 0


            }


        }





        return true


    }









    private fun spacing(
        event: MotionEvent
    ):Float
    {


        if(event.pointerCount < 2)
            return 0f




        val x =
            event.getX(0) -
                    event.getX(1)



        val y =
            event.getY(0) -
                    event.getY(1)





        return sqrt(
            x*x + y*y
        )


    }



}