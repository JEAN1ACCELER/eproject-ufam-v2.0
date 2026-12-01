package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.domain.model.EditalStatus

@Database(
  entities =
    [
      UserEntity::class,
      PasswordCredentialEntity::class,
      ProjectEntity::class,
      TaskEntity::class,
      EditalEntity::class,
      ProjectDocumentEntity::class,
      MeetingAttendanceEntity::class,
      AppNotificationEntity::class,
    ],
  version = 1,
  exportSchema = false,
)
@TypeConverters(Converters::class)
abstract class EProjectDatabase : RoomDatabase() {
  abstract fun userDao(): UserDao

  abstract fun projectDao(): ProjectDao

  abstract fun taskDao(): TaskDao

  abstract fun editalDao(): EditalDao

  abstract fun documentDao(): DocumentDao

  abstract fun attendanceDao(): AttendanceDao

  abstract fun notificationDao(): NotificationDao

  companion object {
    @Volatile private var INSTANCE: EProjectDatabase? = null

    fun getInstance(context: Context): EProjectDatabase {
      return INSTANCE
        ?: synchronized(this) {
          val instance =
            Room.databaseBuilder(
                context.applicationContext,
                EProjectDatabase::class.java,
                "eproject_ufam.db",
              )
              .build()
          INSTANCE = instance
          instance
        }
    }
  }
}

object EditalSeeder {
  suspend fun ensureReferenceEditaisSeeded(editalDao: EditalDao) {
    if (editalDao.countEditais() > 0) return
    val now = System.currentTimeMillis()
    val dayMs = 86_400_000L
    editalDao.insertEditais(
      listOf(
        EditalEntity(
          code = "EDITAL PROPESP 018/2026",
          title = "PIBIC / PIBITI — Iniciação Científica e Tecnológica UFAM",
          origin = "PROPESP",
          area = "Ciência, Tecnologia e Inovação",
          publishedDate = now - 14 * dayMs,
          deadlineDate = now + 22 * dayMs,
          status = EditalStatus.ABERTO,
          summary =
            "Seleção de projetos de pesquisa científica e desenvolvimento tecnológico para bolsistas e voluntários no ICET/Itacoatiara e demais unidades.",
        ),
        EditalEntity(
          code = "EDITAL PROEXT 009/2026",
          title = "PACE / PIBEX — Ações Curriculares e Projetos de Extensão",
          origin = "PROEXT",
          area = "Extensão Universitária",
          publishedDate = now - 10 * dayMs,
          deadlineDate = now + 15 * dayMs,
          status = EditalStatus.ABERTO,
          summary =
            "Fomento a ações de extensão universitária integradas às comunidades do Médio Amazonas, com certificação e acompanhamento semestral.",
        ),
        EditalEntity(
          code = "EDITAL FAPEAM 004/2026",
          title = "PAPAC — Apoio à Pesquisa Aplicada no Interior do Amazonas",
          origin = "FAPEAM",
          area = "Desenvolvimento Regional",
          publishedDate = now - 5 * dayMs,
          deadlineDate = now + 38 * dayMs,
          status = EditalStatus.ABERTO,
          summary =
            "Subvenção para grupos de pesquisa sediados em campi do interior do Amazonas focados em engenharia, computação e sustentabilidade.",
        ),
        EditalEntity(
          code = "EDITAL PROPESP 024/2026",
          title = "Apoio à Publicação Científica e Participação em Eventos",
          origin = "PROPESP",
          area = "Pós-Graduação e Pesquisa",
          publishedDate = now + 4 * dayMs,
          deadlineDate = now + 60 * dayMs,
          status = EditalStatus.EM_BREVE,
          summary =
            "Auxílio para publicação de artigos em periódicos qualificados e apresentação de trabalhos de pesquisa discente.",
        ),
        EditalEntity(
          code = "CHAMADA CNPq 012/2026",
          title = "Universal — Faixas A e B para Grupos Emergentes",
          origin = "CNPq",
          area = "Engenharia de Software e Sistemas",
          publishedDate = now - 45 * dayMs,
          deadlineDate = now - 3 * dayMs,
          status = EditalStatus.ENCERRADO,
          summary =
            "Chamada nacional encerrada para submissão de projetos multidisciplinares de pesquisa científica e tecnológica.",
        ),
      )
    )
  }
}
