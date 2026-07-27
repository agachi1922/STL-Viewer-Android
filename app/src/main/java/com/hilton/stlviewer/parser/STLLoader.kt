package com.hilton.stlviewer.parser


import com.hilton.stlviewer.model.Mesh
import com.hilton.stlviewer.model.Triangle
import com.hilton.stlviewer.model.Vertex
import java.io.InputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder



class STLLoader {



    fun load(
        inputStream: InputStream
    ): Mesh {


        val data =
            inputStream.readBytes()



        return if(isBinary(data))
        {

            loadBinary(data)

        }
        else
        {

            loadAscii(
                String(data)
            )

        }


    }









    private fun isBinary(
        data: ByteArray
    ): Boolean {


        if(data.size < 84)
            return false



        return try {


            val count =
                ByteBuffer
                    .wrap(
                        data,
                        80,
                        4
                    )
                    .order(
                        ByteOrder.LITTLE_ENDIAN
                    )
                    .int




            val expected =
                84L +
                        count.toLong() * 50L



            expected <= data.size



        }
        catch(e:Exception)
        {

            false

        }


    }









    private fun loadBinary(
        data: ByteArray
    ): Mesh {


        val mesh =
            Mesh()



        val buffer =
            ByteBuffer
                .wrap(data)
                .order(
                    ByteOrder.LITTLE_ENDIAN
                )



        /*
            Header STL
            80 byte
        */

        buffer.position(80)



        val triangleCount =
            buffer.int






        repeat(triangleCount)
        {



            /*
                normal bawaan STL
                dilewati
            */

            buffer.float
            buffer.float
            buffer.float






            val v1 =
                Vertex(

                    buffer.float,

                    buffer.float,

                    buffer.float

                )





            val v2 =
                Vertex(

                    buffer.float,

                    buffer.float,

                    buffer.float

                )






            val v3 =
                Vertex(

                    buffer.float,

                    buffer.float,

                    buffer.float

                )






            val normal =
                calculateNormal(
                    v1,
                    v2,
                    v3
                )






            mesh.addTriangle(

                Triangle(

                    normal,

                    v1,

                    v2,

                    v3

                )

            )





            /*
                attribute byte count
            */

            buffer.short



        }




        return mesh


    }









    private fun loadAscii(
        text:String
    ):Mesh {


        val mesh =
            Mesh()



        val vertices =
            mutableListOf<Vertex>()






        text.lines()
            .forEach { line ->



                val split =
                    line.trim()
                        .split(
                            Regex("\\s+")
                        )



                if(
                    split.size == 4 &&
                    split[0]
                        .equals(
                            "vertex",
                            true
                        )
                )
                {


                    vertices.add(

                        Vertex(

                            split[1].toFloat(),

                            split[2].toFloat(),

                            split[3].toFloat()

                        )

                    )


                }


            }







        var index = 0



        while(
            index + 2 < vertices.size
        )
        {



            val v1 =
                vertices[index]


            val v2 =
                vertices[index+1]


            val v3 =
                vertices[index+2]





            mesh.addTriangle(

                Triangle(

                    calculateNormal(
                        v1,
                        v2,
                        v3
                    ),

                    v1,

                    v2,

                    v3

                )

            )



            index += 3


        }





        return mesh


    }









    private fun calculateNormal(
        a:Vertex,
        b:Vertex,
        c:Vertex
    ):Vertex {


        val ux =
            b.x - a.x


        val uy =
            b.y - a.y


        val uz =
            b.z - a.z





        val vx =
            c.x - a.x


        val vy =
            c.y - a.y


        val vz =
            c.z - a.z






        val nx =
            uy*vz -
                    uz*vy



        val ny =
            uz*vx -
                    ux*vz



        val nz =
            ux*vy -
                    uy*vx





        return Vertex(

            nx,

            ny,

            nz

        )


    }



}