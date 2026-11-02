@param org.example.ToDo toDo

<view xmlns="https://hyperview.org/hyperview" id="${"todo" + toDo.id()}" style="Row">
    <text style="Toggle" verb="post" href="${"/todos/" + toDo.id() + "/update-status"}"
          action="replace" target="todoapp">${toDo.completed() ? "☑" : "☐"}</text>
    <text style="${toDo.completed() ? "TodoText Completed" : "TodoText"}"
          href="${"/todos/" + toDo.id() + "/edit"}"
          action="replace" target="${"todo" + toDo.id()}">${toDo.text()}</text>
    <text style="Action" verb="post" href="${"/todos/" + toDo.id() + "/delete"}"
          action="replace" target="todoapp">Delete</text>
</view>
