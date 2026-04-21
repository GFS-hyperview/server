@import org.example.ToDo
@import org.example.Utils
@param ToDo toDo

<li id="${"todo"+toDo.id()}" class="">
    <input class="toggle" type="checkbox" checked="${toDo.completed()}">
    <label>${toDo.text()}</label>
    <button class="destroy"></button>
</li>