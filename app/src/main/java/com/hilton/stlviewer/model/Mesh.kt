package com.hilton.stlviewer.model


class Mesh {


    private val triangles =
        mutableListOf<Triangle>()




    fun addTriangle(
        triangle: Triangle
    ) {

        triangles.add(
            triangle
        )

    }






    fun getTriangles(): List<Triangle> {

        return triangles

    }






    fun getTriangleCount(): Int {

        return triangles.size

    }






    fun getVertexCount(): Int {

        return triangles.size * 3

    }







    fun getVertexArray(): FloatArray {


        val vertices =
            ArrayList<Float>()





        for(triangle in triangles)
        {


            vertices.add(
                triangle.v1.x
            )

            vertices.add(
                triangle.v1.y
            )

            vertices.add(
                triangle.v1.z
            )





            vertices.add(
                triangle.v2.x
            )

            vertices.add(
                triangle.v2.y
            )

            vertices.add(
                triangle.v2.z
            )





            vertices.add(
                triangle.v3.x
            )

            vertices.add(
                triangle.v3.y
            )

            vertices.add(
                triangle.v3.z
            )


        }





        return vertices.toFloatArray()


    }








    fun getNormalArray(): FloatArray {


        val normals =
            ArrayList<Float>()




        for(triangle in triangles)
        {


            repeat(3)
            {


                normals.add(
                    triangle.normal.x
                )


                normals.add(
                    triangle.normal.y
                )


                normals.add(
                    triangle.normal.z
                )


            }


        }



        return normals.toFloatArray()


    }








    fun calculateBounds(): FloatArray {


        if(triangles.isEmpty())
        {


            return floatArrayOf(
                0f,
                0f,
                0f,
                0f,
                0f,
                0f
            )

        }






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







        for(triangle in triangles)
        {


            val vertices =
                listOf(
                    triangle.v1,
                    triangle.v2,
                    triangle.v3
                )




            for(vertex in vertices)
            {


                if(vertex.x < minX)
                    minX = vertex.x


                if(vertex.y < minY)
                    minY = vertex.y


                if(vertex.z < minZ)
                    minZ = vertex.z





                if(vertex.x > maxX)
                    maxX = vertex.x


                if(vertex.y > maxY)
                    maxY = vertex.y


                if(vertex.z > maxZ)
                    maxZ = vertex.z


            }


        }







        return floatArrayOf(

            minX,
            minY,
            minZ,

            maxX,
            maxY,
            maxZ

        )


    }









    fun getCenter(): FloatArray {


        val bounds =
            calculateBounds()



        return floatArrayOf(

            (bounds[0] + bounds[3]) / 2f,

            (bounds[1] + bounds[4]) / 2f,

            (bounds[2] + bounds[5]) / 2f

        )


    }









    fun getSize(): Float {


        val bounds =
            calculateBounds()



        val x =
            bounds[3] - bounds[0]


        val y =
            bounds[4] - bounds[1]


        val z =
            bounds[5] - bounds[2]



        return maxOf(
            x,
            y,
            z
        )


    }








    fun clear()
    {

        triangles.clear()

    }



}